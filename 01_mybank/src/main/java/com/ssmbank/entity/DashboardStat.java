package com.ssmbank.entity;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 后台数据看板统计模型
 */
public class DashboardStat implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 客户总数 */
    private Long customerCount;
    /** 账户总数 */
    private Long accountCount;
    /** 冻结账户数 */
    private Long frozenAccountCount;
    /** 全行存款余额合计 */
    private BigDecimal totalBalance;
    /** 未结清贷款余额合计（本金 - 已还） */
    private BigDecimal loanOutstanding;
    /** 待审批贷款数 */
    private Long pendingLoanCount;
    /** 今日交易笔数 */
    private Long todayTxnCount;
    /** 今日交易金额合计 */
    private BigDecimal todayTxnAmount;

    public Long getCustomerCount() {
        return customerCount;
    }

    public void setCustomerCount(Long customerCount) {
        this.customerCount = customerCount;
    }

    public Long getAccountCount() {
        return accountCount;
    }

    public void setAccountCount(Long accountCount) {
        this.accountCount = accountCount;
    }

    public Long getFrozenAccountCount() {
        return frozenAccountCount;
    }

    public void setFrozenAccountCount(Long frozenAccountCount) {
        this.frozenAccountCount = frozenAccountCount;
    }

    public BigDecimal getTotalBalance() {
        return totalBalance;
    }

    public void setTotalBalance(BigDecimal totalBalance) {
        this.totalBalance = totalBalance;
    }

    public BigDecimal getLoanOutstanding() {
        return loanOutstanding;
    }

    public void setLoanOutstanding(BigDecimal loanOutstanding) {
        this.loanOutstanding = loanOutstanding;
    }

    public Long getPendingLoanCount() {
        return pendingLoanCount;
    }

    public void setPendingLoanCount(Long pendingLoanCount) {
        this.pendingLoanCount = pendingLoanCount;
    }

    public Long getTodayTxnCount() {
        return todayTxnCount;
    }

    public void setTodayTxnCount(Long todayTxnCount) {
        this.todayTxnCount = todayTxnCount;
    }

    public BigDecimal getTodayTxnAmount() {
        return todayTxnAmount;
    }

    public void setTodayTxnAmount(BigDecimal todayTxnAmount) {
        this.todayTxnAmount = todayTxnAmount;
    }
}
