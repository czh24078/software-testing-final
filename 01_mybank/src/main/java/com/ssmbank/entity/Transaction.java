package com.ssmbank.entity;

import com.ssmbank.common.Constants;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户交易流水
 */
public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    /** 交易流水号 */
    private String txnNo;
    private Long accountId;
    private String accountNo;
    /** 交易类型 */
    private String txnType;
    /** 交易金额（正数） */
    private BigDecimal amount;
    /** 交易后余额 */
    private BigDecimal balanceAfter;
    /** 对方账号 */
    private String oppositeAccountNo;
    /** 渠道：WEB / COUNTER / SYSTEM */
    private String channel;
    /** 操作人 */
    private String operator;
    private String remark;
    private LocalDateTime createdAt;

    // ------- 关联查询字段（非表字段） -------
    /** 客户姓名 */
    private String customerName;

    public String getTypeText() {
        return Constants.txnTypeText(txnType);
    }

    /** 是否为资金流入（用于页面显示 + / -） */
    public boolean isInflow() {
        if (txnType == null) {
            return false;
        }
        return Constants.TXN_DEPOSIT.equals(txnType)
                || Constants.TXN_OPEN_DEPOSIT.equals(txnType)
                || Constants.TXN_TRANSFER_IN.equals(txnType)
                || Constants.TXN_LOAN_DISBURSE.equals(txnType);
    }

    /** 交易时间格式化文本（JSP 直接输出） */
    public String getCreatedAtText() {
        if (createdAt == null) {
            return "";
        }
        return createdAt.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getChannelText() {
        if (channel == null) {
            return "网银";
        }
        return switch (channel) {
            case "COUNTER" -> "柜台";
            case "SYSTEM" -> "系统";
            default -> "网银";
        };
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTxnNo() {
        return txnNo;
    }

    public void setTxnNo(String txnNo) {
        this.txnNo = txnNo;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getTxnType() {
        return txnType;
    }

    public void setTxnType(String txnType) {
        this.txnType = txnType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getOppositeAccountNo() {
        return oppositeAccountNo;
    }

    public void setOppositeAccountNo(String oppositeAccountNo) {
        this.oppositeAccountNo = oppositeAccountNo;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
}
