package com.ssmbank.entity;

import java.io.Serializable;

/**
 * 贷款分页查询条件
 */
public class LoanQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 关键字：贷款编号 / 客户姓名 */
    private String keyword;
    /** 所属客户 ID */
    private Long customerId;
    /** 贷款状态 */
    private Integer status;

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

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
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
