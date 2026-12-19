package com.ssmbank.service;

import com.ssmbank.entity.Customer;
import com.ssmbank.entity.CustomerQuery;

import java.math.BigDecimal;

/**
 * 客户业务接口
 */
public interface CustomerService {

    /**
     * 网银注册
     */
    Customer register(String username, String password, String realName,
                      String idCard, String phone, String email);

    /**
     * 网银登录
     */
    Customer login(String username, String password);

    /**
     * 修改个人资料
     */
    void updateProfile(Long customerId, String realName, String phone, String email, String address);

    /**
     * 修改登录密码
     */
    void changePassword(Long customerId, String oldPassword, String newPassword);

    /**
     * 修改交易密码（复用登录密码校验，演示项目合并为同一密码）
     */
    Customer getById(Long customerId);

    /**
     * 后台分页查询客户
     */
    com.ssmbank.common.PageResult<Customer> page(CustomerQuery query);

    /**
     * 冻结 / 解冻客户
     */
    void updateStatus(Long customerId, Integer status);

    /**
     * 客户名下账户总余额
     */
    BigDecimal totalBalance(Long customerId);
}
