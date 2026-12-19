package com.ssmbank.entity;

import java.io.Serializable;

/**
 * 账户分页查询条件
 */
public class AccountQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 关键字：账号 / 客户姓名 / 手机号 */
    private String keyword;
    /** 所属客户 ID（前台限定本人账户） */
    private Long customerId;
    /** 账户类型：CHECKING / SAVINGS / FIXED */
    private String accountType;
    /** 账户状态 */
    private Integer status;

    private int pageNum = 1;
    private int pageSize = 10;

    /** 分页偏移量 */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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
