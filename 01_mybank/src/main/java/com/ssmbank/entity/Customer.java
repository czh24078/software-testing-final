package com.ssmbank.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 银行客户（个人网银用户）
 */
public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    /** 网银登录名 */
    private String username;
    /** 密码摘要 */
    private String password;
    /** 真实姓名 */
    private String realName;
    /** 身份证号 */
    private String idCard;
    /** 手机号 */
    private String phone;
    private String email;
    private String address;
    /** 状态：1 正常 0 冻结 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 账户数量（列表查询时统计） */
    private Integer accountCount;
    /** 账户总余额（列表查询时统计） */
    private java.math.BigDecimal totalBalance;

    public String getStatusText() {
        return status != null && status == 1 ? "正常" : "已冻结";
    }

    /** 注册时间格式化文本 */
    public String getCreatedAtText() {
        if (createdAt == null) {
            return "";
        }
        return createdAt.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /** 身份证号脱敏：保留前 6 位与后 4 位 */
    public String getIdCardMask() {
        if (idCard == null || idCard.length() < 10) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public Integer getAccountCount() {
        return accountCount;
    }

    public void setAccountCount(Integer accountCount) {
        this.accountCount = accountCount;
    }

    public java.math.BigDecimal getTotalBalance() {
        return totalBalance;
    }

    public void setTotalBalance(java.math.BigDecimal totalBalance) {
        this.totalBalance = totalBalance;
    }
}
