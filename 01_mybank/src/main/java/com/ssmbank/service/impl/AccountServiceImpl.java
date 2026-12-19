package com.ssmbank.service.impl;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.common.PageResult;
import com.ssmbank.entity.Account;
import com.ssmbank.entity.AccountQuery;
import com.ssmbank.entity.Customer;
import com.ssmbank.entity.Transaction;
import com.ssmbank.mapper.AccountMapper;
import com.ssmbank.mapper.CustomerMapper;
import com.ssmbank.mapper.TransactionMapper;
import com.ssmbank.service.AccountService;
import com.ssmbank.util.AmountUtil;
import com.ssmbank.util.SerialNoUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户业务实现。
 * <p>
 * 所有资金变动均在同一数据库事务内完成：先对账户行加锁（SELECT ... FOR UPDATE），
 * 再校验状态与余额，最后更新余额并写入交易流水，保证余额与流水严格一致。
 */
@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);

    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;
    private final CustomerMapper customerMapper;

    public AccountServiceImpl(AccountMapper accountMapper, TransactionMapper transactionMapper,
                              CustomerMapper customerMapper) {
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
        this.customerMapper = customerMapper;
    }

    @Override
    public List<Account> listByCustomer(Long customerId) {
        return accountMapper.selectByCustomerId(customerId);
    }

    @Override
    public BigDecimal totalBalance(Long customerId) {
        BigDecimal total = accountMapper.sumBalanceByCustomer(customerId);
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    public Account getById(Long accountId) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        return account;
    }

    @Override
    public Account getByAccountNo(String accountNo) {
        if (!StringUtils.hasText(accountNo)) {
            throw new BusinessException("账号不能为空");
        }
        Account account = accountMapper.selectByAccountNo(accountNo.trim());
        if (account == null) {
            throw new BusinessException("账户不存在，请核对账号");
        }
        return account;
    }

    @Override
    public Account getOwned(Long accountId, Long customerId) {
        Account account = getById(accountId);
        if (customerId != null && !customerId.equals(account.getCustomerId())) {
            throw new BusinessException("无权操作该账户");
        }
        return account;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Account open(Long customerId, String accountType, BigDecimal initialAmount,
                        String branch, String operator) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        if (customer.getStatus() == null || customer.getStatus() != Constants.CUSTOMER_NORMAL) {
            throw new BusinessException("账号已被冻结，无法开户");
        }
        if (!Constants.TYPE_CHECKING.equals(accountType)
                && !Constants.TYPE_SAVINGS.equals(accountType)
                && !Constants.TYPE_FIXED.equals(accountType)) {
            throw new BusinessException("账户类型不合法");
        }
        BigDecimal amount = AmountUtil.scale(initialAmount == null ? BigDecimal.ZERO : initialAmount);
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("开户存入金额不能为负数");
        }
        if (amount.compareTo(new BigDecimal(Constants.DEPOSIT_LIMIT)) > 0) {
            throw new BusinessException("开户存入金额不得超过 " + Constants.DEPOSIT_LIMIT + " 元");
        }

        Account account = new Account();
        account.setAccountNo(generateAccountNo());
        account.setCustomerId(customerId);
        account.setAccountType(accountType);
        account.setBalance(amount);
        account.setStatus(Constants.ACCOUNT_NORMAL);
        account.setBranch(StringUtils.hasText(branch) ? branch.trim() : "总行营业部");
        if (accountMapper.insert(account) <= 0) {
            throw new BusinessException("开户失败，请稍后重试");
        }
        // 开户存入金额大于 0 时写入一条开户存入流水
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            writeTxn(account, Constants.TXN_OPEN_DEPOSIT, amount, amount, null,
                    "WEB", operator, "开户存入");
        }
        log.info("开户成功 accountNo={} customerId={} type={} amount={}",
                account.getAccountNo(), customerId, accountType, amount);
        return account;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deposit(Long accountId, BigDecimal amount, String channel, String operator, Long customerId) {
        BigDecimal amt = checkAmount(amount, Constants.DEPOSIT_LIMIT, "存款");
        checkCustomer(customerId);
        Account account = lockAccount(accountId);
        checkOwnership(account, customerId);
        checkAccountNormal(account);

        if (accountMapper.addBalance(account.getId(), amt) <= 0) {
            throw new BusinessException("存款失败，请稍后重试");
        }
        BigDecimal balanceAfter = AmountUtil.scale(account.getBalance().add(amt));
        writeTxn(account, Constants.TXN_DEPOSIT, amt, balanceAfter, null,
                channel, operator, "现金存款");
        log.info("存款成功 accountNo={} amount={} balanceAfter={}", account.getAccountNo(), amt, balanceAfter);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long accountId, BigDecimal amount, String channel, String operator, Long customerId) {
        BigDecimal amt = checkAmount(amount, Constants.WITHDRAW_LIMIT, "取款");
        checkCustomer(customerId);
        Account account = lockAccount(accountId);
        checkOwnership(account, customerId);
        checkAccountNormal(account);
        if (account.getBalance().compareTo(amt) < 0) {
            throw new BusinessException("账户余额不足，当前可用余额 " + AmountUtil.format(account.getBalance()) + " 元");
        }
        if (accountMapper.subBalance(account.getId(), amt) <= 0) {
            throw new BusinessException("余额不足，取款失败");
        }
        BigDecimal balanceAfter = AmountUtil.scale(account.getBalance().subtract(amt));
        writeTxn(account, Constants.TXN_WITHDRAW, amt, balanceAfter, null,
                channel, operator, "现金取款");
        log.info("取款成功 accountNo={} amount={} balanceAfter={}", account.getAccountNo(), amt, balanceAfter);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(Long fromAccountId, String toAccountNo, BigDecimal amount,
                         String remark, String operator, Long customerId) {
        BigDecimal amt = checkAmount(amount, Constants.TRANSFER_LIMIT, "转账");
        if (!StringUtils.hasText(toAccountNo)) {
            throw new BusinessException("请填写转入账号");
        }
        checkCustomer(customerId);

        Account source = getById(fromAccountId);
        checkOwnership(source, customerId);
        Account target = accountMapper.selectByAccountNo(toAccountNo.trim());
        if (target == null) {
            throw new BusinessException("转入账户不存在，请核对账号");
        }
        if (target.getId().equals(source.getId())) {
            throw new BusinessException("不能向同一账户转账");
        }

        // 按账号升序加锁，避免两个并发反向转账互相等待造成死锁
        Account lockedSource;
        Account lockedTarget;
        if (source.getAccountNo().compareTo(target.getAccountNo()) < 0) {
            lockedSource = accountMapper.selectByAccountNoForUpdate(source.getAccountNo());
            lockedTarget = accountMapper.selectByAccountNoForUpdate(target.getAccountNo());
        } else {
            lockedTarget = accountMapper.selectByAccountNoForUpdate(target.getAccountNo());
            lockedSource = accountMapper.selectByAccountNoForUpdate(source.getAccountNo());
        }
        checkAccountNormal(lockedSource);
        checkAccountNormal(lockedTarget);
        if (lockedSource.getBalance().compareTo(amt) < 0) {
            throw new BusinessException("账户余额不足，当前可用余额 "
                    + AmountUtil.format(lockedSource.getBalance()) + " 元");
        }

        if (accountMapper.subBalance(lockedSource.getId(), amt) <= 0) {
            throw new BusinessException("余额不足，转账失败");
        }
        if (accountMapper.addBalance(lockedTarget.getId(), amt) <= 0) {
            throw new BusinessException("转入账户入账失败，请稍后重试");
        }

        String memo = StringUtils.hasText(remark) ? remark.trim() : "网银转账";
        BigDecimal sourceAfter = AmountUtil.scale(lockedSource.getBalance().subtract(amt));
        BigDecimal targetAfter = AmountUtil.scale(lockedTarget.getBalance().add(amt));
        writeTxn(lockedSource, Constants.TXN_TRANSFER_OUT, amt, sourceAfter,
                lockedTarget.getAccountNo(), "WEB", operator, memo);
        writeTxn(lockedTarget, Constants.TXN_TRANSFER_IN, amt, targetAfter,
                lockedSource.getAccountNo(), "WEB", operator, memo);
        log.info("转账成功 from={} to={} amount={}", lockedSource.getAccountNo(),
                lockedTarget.getAccountNo(), amt);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long accountId, Integer status) {
        if (status == null || (status != Constants.ACCOUNT_NORMAL && status != Constants.ACCOUNT_FROZEN)) {
            throw new BusinessException("账户状态不合法，仅支持冻结或解冻");
        }
        Account account = lockAccount(accountId);
        if (account.getStatus() != null && account.getStatus() == Constants.ACCOUNT_CLOSED) {
            throw new BusinessException("账户已销户，无法变更状态");
        }
        if (status.equals(account.getStatus())) {
            throw new BusinessException("账户当前已处于该状态");
        }
        if (accountMapper.updateStatus(accountId, status) <= 0) {
            throw new BusinessException("状态变更失败，请稍后重试");
        }
        log.info("账户状态变更 accountNo={} status={}", account.getAccountNo(), status);
    }

    @Override
    public PageResult<Account> page(AccountQuery query) {
        AccountQuery q = normalize(query);
        long total = accountMapper.countPage(q);
        List<Account> list = total == 0 ? List.of() : accountMapper.selectPage(q);
        return PageResult.of(q.getPageNum(), q.getPageSize(), total, list);
    }

    // ==================== 私有方法 ====================

    /**
     * 生成未被占用的账号（最多重试 10 次）
     */
    private String generateAccountNo() {
        for (int i = 0; i < 10; i++) {
            String candidate = SerialNoUtil.nextAccountNo();
            if (accountMapper.countByAccountNo(candidate) == 0) {
                return candidate;
            }
        }
        throw new BusinessException("账号生成失败，请重试");
    }

    /**
     * 金额合法性校验：大于 0 且不超过单笔上限
     */
    private BigDecimal checkAmount(BigDecimal amount, String limit, String actionName) {
        if (amount == null) {
            throw new BusinessException("请输入" + actionName + "金额");
        }
        BigDecimal amt = AmountUtil.scale(amount);
        if (amt.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(actionName + "金额必须大于 0");
        }
        if (amt.compareTo(new BigDecimal(limit)) > 0) {
            throw new BusinessException(actionName + "金额不得超过 " + limit + " 元");
        }
        return amt;
    }

    /**
     * 校验客户状态（柜台代办时 customerId 为 null，跳过）
     */
    private void checkCustomer(Long customerId) {
        if (customerId == null) {
            return;
        }
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        if (customer.getStatus() == null || customer.getStatus() != Constants.CUSTOMER_NORMAL) {
            throw new BusinessException("账号已被冻结，无法办理业务");
        }
    }

    private Account lockAccount(Long accountId) {
        if (accountId == null) {
            throw new BusinessException("账户 ID 不能为空");
        }
        Account account = accountMapper.selectByIdForUpdate(accountId);
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        return account;
    }

    private void checkOwnership(Account account, Long customerId) {
        if (customerId != null && !customerId.equals(account.getCustomerId())) {
            throw new BusinessException("无权操作该账户");
        }
    }

    private void checkAccountNormal(Account account) {
        if (account.getStatus() == null) {
            throw new BusinessException("账户状态异常，无法交易");
        }
        if (account.getStatus() == Constants.ACCOUNT_CLOSED) {
            throw new BusinessException("账户【" + account.getAccountNo() + "】已销户，无法交易");
        }
        if (account.getStatus() != Constants.ACCOUNT_NORMAL) {
            throw new BusinessException("账户【" + account.getAccountNo() + "】已冻结，无法交易");
        }
    }

    /**
     * 写入一条交易流水
     */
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

    private AccountQuery normalize(AccountQuery query) {
        AccountQuery q = query == null ? new AccountQuery() : query;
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
