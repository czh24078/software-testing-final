package com.ssmbank.entity;

import com.ssmbank.common.Constants;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 银行账户
 */
public class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    /** 银行账号 */
    private String accountNo;
    /** 所属客户 ID */
    private Long customerId;
    /** 账户类型：CHECKING / SAVINGS / FIXED */
    private String accountType;
    /** 余额 */
    private BigDecimal balance;
    /** 状态：1 正常 0 冻结 2 销户 */
    private Integer status;
    /** 开户网点 */
    private String branch;
    private LocalDateTime openTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ------- 关联查询字段（非表字段） -------
    /** 客户姓名 */
    private String customerName;
    /** 客户手机号 */
    private String customerPhone;
    /** 客户登录名 */
    private String customerUsername;

    public String getTypeText() {
        return Constants.accountTypeText(accountType);
    }

    public String getStatusText() {
        return Constants.accountStatusText(status);
    }

    /** 开户时间格式化文本 */
    public String getOpenTimeText() {
        if (openTime == null) {
            return "";
        }
        return openTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /** 是否可正常收付 */
    public boolean isNormal() {
        return status != null && status == Constants.ACCOUNT_NORMAL;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public LocalDateTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalDateTime openTime) {
        this.openTime = openTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerUsername() {
        return customerUsername;
    }

    public void setCustomerUsername(String customerUsername) {
        this.customerUsername = customerUsername;
    }
}
