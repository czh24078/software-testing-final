package com.ssmbank.entity;

import java.io.Serializable;

/**
 * 交易流水分页查询条件
 */
public class TransactionQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 关键字：流水号 / 账号 / 备注 */
    private String keyword;
    /** 指定账户（账户明细页使用） */
    private Long accountId;
    /** 指定客户（前台数据隔离） */
    private Long customerId;
    /** 交易类型 */
    private String txnType;
    /** 起始日期（yyyy-MM-dd） */
    private String startDate;
    /** 结束日期（yyyy-MM-dd） */
    private String endDate;

    private int pageNum = 1;
    private int pageSize = 10;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getTxnType() {
        return txnType;
    }

    public void setTxnType(String txnType) {
        this.txnType = txnType;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
