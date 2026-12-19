package com.ssmbank.service.impl;

import com.ssmbank.common.Constants;
import com.ssmbank.entity.DashboardStat;
import com.ssmbank.mapper.AccountMapper;
import com.ssmbank.mapper.CustomerMapper;
import com.ssmbank.mapper.LoanMapper;
import com.ssmbank.mapper.TransactionMapper;
import com.ssmbank.service.StatsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 后台数据看板统计实现
 */
@Service
public class StatsServiceImpl implements StatsService {

    private final CustomerMapper customerMapper;
    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;
    private final LoanMapper loanMapper;

    public StatsServiceImpl(CustomerMapper customerMapper, AccountMapper accountMapper,
                            TransactionMapper transactionMapper, LoanMapper loanMapper) {
        this.customerMapper = customerMapper;
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
        this.loanMapper = loanMapper;
    }

    @Override
    public DashboardStat dashboard() {
        DashboardStat stat = new DashboardStat();
        stat.setCustomerCount(customerMapper.countAll());
        stat.setAccountCount(accountMapper.countAll());
        stat.setFrozenAccountCount(accountMapper.countByStatus(Constants.ACCOUNT_FROZEN));
        stat.setTotalBalance(nullToZero(accountMapper.sumBalance()));
        stat.setLoanOutstanding(nullToZero(loanMapper.sumOutstanding()));
        stat.setPendingLoanCount(loanMapper.countPending());
        stat.setTodayTxnCount(transactionMapper.countToday());
        stat.setTodayTxnAmount(nullToZero(transactionMapper.sumTodayAmount()));
        return stat;
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
