package com.ssmbank.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统管理员 / 柜员
 */
public class Admin implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    /** 登录账号 */
    private String username;
    /** 密码摘要 */
    private String password;
    /** 姓名 */
    private String realName;
    /** 角色：ADMIN / TELLER */
    private String role;
    /** 状态：1 启用 0 停用 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getRoleText() {
        if (role == null) {
            return "未知";
        }
        return "ADMIN".equals(role) ? "管理员" : "柜员";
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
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
}
