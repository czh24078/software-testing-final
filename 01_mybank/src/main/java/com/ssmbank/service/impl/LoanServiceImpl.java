package com.ssmbank.service.impl;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.common.PageResult;
import com.ssmbank.entity.Account;
import com.ssmbank.entity.Loan;
import com.ssmbank.entity.LoanQuery;
import com.ssmbank.entity.Transaction;
import com.ssmbank.mapper.AccountMapper;
import com.ssmbank.mapper.LoanMapper;
import com.ssmbank.mapper.TransactionMapper;
import com.ssmbank.service.LoanService;
import com.ssmbank.util.AmountUtil;
import com.ssmbank.util.SerialNoUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 贷款业务实现：申请 → 审批放款 → 还款 → 结清
 */
@Service
public class LoanServiceImpl implements LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanServiceImpl.class);

    private final LoanMapper loanMapper;
    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    public LoanServiceImpl(LoanMapper loanMapper, AccountMapper accountMapper,
                           TransactionMapper transactionMapper) {
        this.loanMapper = loanMapper;
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(Long customerId, Long accountId, BigDecimal amount, Integer termMonths, String purpose) {
        if (amount == null) {
            throw new BusinessException("请输入贷款金额");
        }
        BigDecimal amt = AmountUtil.scale(amount);
        if (amt.compareTo(new BigDecimal(Constants.LOAN_MIN)) < 0
                || amt.compareTo(new BigDecimal(Constants.LOAN_MAX)) > 0) {
            throw new BusinessException("贷款金额需在 " + Constants.LOAN_MIN + " ~ " + Constants.LOAN_MAX + " 元之间");
        }
        if (termMonths == null || !(termMonths == 3 || termMonths == 6
                || termMonths == 12 || termMonths == 24 || termMonths == 36)) {
            throw new BusinessException("贷款期限仅支持 3/6/12/24/36 个月");
        }
        if (!StringUtils.hasText(purpose)) {
            throw new BusinessException("请填写贷款用途");
        }
        if (purpose.trim().length() > 100) {
            throw new BusinessException("贷款用途不能超过 100 个字符");
        }
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw new BusinessException("收款账户不存在");
        }
        if (!customerId.equals(account.getCustomerId())) {
            throw new BusinessException("收款账户必须为本人账户");
        }
        if (account.getStatus() == null || account.getStatus() != Constants.ACCOUNT_NORMAL) {
            throw new BusinessException("收款账户状态异常，请选择正常状态的账户");
        }

        BigDecimal rate = Constants.loanRate(termMonths);
        // 应还总额 = 本金 × (1 + 年利率 × 期限年数)，保留 2 位小数
        BigDecimal totalRepay = amt
                .multiply(BigDecimal.ONE.add(rate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(termMonths))
                        .divide(BigDecimal.valueOf(12), 6, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);

        Loan loan = new Loan();
        loan.setLoanNo(SerialNoUtil.nextLoanNo());
        loan.setCustomerId(customerId);
        loan.setAccountId(accountId);
        loan.setAmount(amt);
        loan.setRate(rate);
        loan.setTermMonths(termMonths);
        loan.setPurpose(purpose.trim());
        loan.setTotalRepay(totalRepay);
        loan.setRepayAmount(BigDecimal.ZERO);
        loan.setStatus(Constants.LOAN_PENDING);
        if (loanMapper.insert(loan) <= 0) {
            throw new BusinessException("贷款申请提交失败，请稍后重试");
        }
        log.info("贷款申请提交 loanNo={} customerId={} amount={} term={}",
                loan.getLoanNo(), customerId, amt, termMonths);
    }

    @Override
    public List<Loan> listByCustomer(Long customerId) {
        return loanMapper.selectByCustomerId(customerId);
    }

    @Override
    public PageResult<Loan> page(LoanQuery query) {
        LoanQuery q = normalize(query);
        long total = loanMapper.countPage(q);
        List<Loan> list = total == 0 ? List.of() : loanMapper.selectPage(q);
        return PageResult.of(q.getPageNum(), q.getPageSize(), total, list);
    }

    @Override
    public Loan getById(Long loanId) {
        Loan loan = loanMapper.selectById(loanId);
        if (loan == null) {
            throw new BusinessException("贷款记录不存在");
        }
        return loan;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long loanId, String approver, String remark) {
        Loan loan = lockLoan(loanId);
        if (loan.getStatus() != Constants.LOAN_PENDING) {
            throw new BusinessException("仅待审批的贷款可以审批");
        }
        Account account = accountMapper.selectByIdForUpdate(loan.getAccountId());
        if (account == null) {
            throw new BusinessException("放款账户不存在");
        }
        if (account.getStatus() == null || account.getStatus() != Constants.ACCOUNT_NORMAL) {
            throw new BusinessException("放款账户状态异常，无法放款");
        }
        String memo = StringUtils.hasText(remark) ? remark.trim() : "审批通过";
        if (loanMapper.approve(loanId, approver, memo) <= 0) {
            throw new BusinessException("审批失败，请刷新后重试");
        }
        // 放款入账
        if (accountMapper.addBalance(account.getId(), loan.getAmount()) <= 0) {
            throw new BusinessException("放款入账失败，请稍后重试");
        }
        BigDecimal balanceAfter = AmountUtil.scale(account.getBalance().add(loan.getAmount()));
        writeTxn(account, Constants.TXN_LOAN_DISBURSE, loan.getAmount(), balanceAfter,
                null, "SYSTEM", approver, "贷款放款 " + loan.getLoanNo());
        log.info("贷款审批通过并放款 loanNo={} accountNo={} amount={}",
                loan.getLoanNo(), account.getAccountNo(), loan.getAmount());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long loanId, String approver, String remark) {
        Loan loan = lockLoan(loanId);
        if (loan.getStatus() != Constants.LOAN_PENDING) {
            throw new BusinessException("仅待审批的贷款可以拒绝");
        }
        String memo = StringUtils.hasText(remark) ? remark.trim() : "综合评估未通过";
        if (loanMapper.reject(loanId, approver, memo) <= 0) {
            throw new BusinessException("操作失败，请刷新后重试");
        }
        log.info("贷款申请被拒绝 loanNo={} approver={}", loan.getLoanNo(), approver);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void repay(Long loanId, Long customerId, BigDecimal amount) {
        if (amount == null) {
            throw new BusinessException("请输入还款金额");
        }
        BigDecimal amt = AmountUtil.scale(amount);
        if (amt.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("还款金额必须大于 0");
        }
        Loan loan = lockLoan(loanId);
        if (customerId != null && !customerId.equals(loan.getCustomerId())) {
            throw new BusinessException("无权操作该笔贷款");
        }
        if (loan.getStatus() != Constants.LOAN_APPROVED) {
            throw new BusinessException("当前贷款状态不支持还款");
        }
        BigDecimal remaining = AmountUtil.scale(loan.getTotalRepay().subtract(loan.getRepayAmount()));
        if (amt.compareTo(remaining) > 0) {
            throw new BusinessException("还款金额不能超过剩余应还金额 " + AmountUtil.format(remaining) + " 元");
        }
        Account account = accountMapper.selectByIdForUpdate(loan.getAccountId());
        if (account == null) {
            throw new BusinessException("还款账户不存在");
        }
        if (account.getStatus() == null || account.getStatus() != Constants.ACCOUNT_NORMAL) {
            throw new BusinessException("还款账户状态异常，无法扣款");
        }
        if (account.getBalance().compareTo(amt) < 0) {
            throw new BusinessException("还款账户余额不足，当前余额 "
                    + AmountUtil.format(account.getBalance()) + " 元");
        }
        if (accountMapper.subBalance(account.getId(), amt) <= 0) {
            throw new BusinessException("扣款失败，请稍后重试");
        }
        if (loanMapper.addRepay(loanId, amt) <= 0) {
            throw new BusinessException("还款失败，请稍后重试");
        }
        BigDecimal balanceAfter = AmountUtil.scale(account.getBalance().subtract(amt));
        writeTxn(account, Constants.TXN_LOAN_REPAY, amt, balanceAfter,
                null, "WEB", "customer", "贷款还款 " + loan.getLoanNo());
        if (amt.compareTo(remaining) == 0) {
            loanMapper.settle(loanId);
            log.info("贷款已结清 loanNo={}", loan.getLoanNo());
        }
        log.info("贷款还款成功 loanNo={} amount={} balanceAfter={}", loan.getLoanNo(), amt, balanceAfter);
    }

    // ==================== 私有方法 ====================

    private Loan lockLoan(Long loanId) {
        if (loanId == null) {
            throw new BusinessException("贷款 ID 不能为空");
        }
        Loan loan = loanMapper.selectByIdForUpdate(loanId);
        if (loan == null) {
            throw new BusinessException("贷款记录不存在");
        }
        return loan;
    }

    private void writeTxn(Account account, String txnType, BigDecimal amount, BigDecimal balanceAfter,
                          String oppositeAccountNo, String channel, String operator, String remark) {
        Transaction txn = new Transaction();
        txn.setTxnNo(SerialNoUtil.nextTxnNo());
        txn.setAccountId(account.getId());
        txn.setAccountNo(account.getAccountNo());
        txn.setTxnType(txnType);
        txn.setAmount(AmountUtil.scale(amount));
        txn.setBalanceAfter(AmountUtil.scale(balanceAfter));
        txn.setOppositeAccountNo(oppositeAccountNo);
        txn.setChannel(channel);
        txn.setOperator(operator);
        txn.setRemark(remark);
        if (transactionMapper.insert(txn) <= 0) {
            throw new BusinessException("交易流水写入失败，请稍后重试");
        }
    }

    private LoanQuery normalize(LoanQuery query) {
        LoanQuery q = query == null ? new LoanQuery() : query;
        if (q.getPageNum() <= 0) {
            q.setPageNum(1);
        }
        if (q.getPageSize() <= 0) {
            q.setPageSize(10);
        }
        if (q.getPageSize() > 100) {
            q.setPageSize(100);
        }
        if (q.getKeyword() != null) {
            q.setKeyword(q.getKeyword().trim());
        }
        return q;
    }
}
