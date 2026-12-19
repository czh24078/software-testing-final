package com.ssmbank.entity;

import java.io.Serializable;

/**
 * 客户分页查询条件
 */
public class CustomerQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 关键字：登录名 / 姓名 / 手机号 / 身份证 */
    private String keyword;
    /** 状态：1 正常 0 冻结 */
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
