package com.ssmbank.service;

import com.ssmbank.common.PageResult;
import com.ssmbank.entity.Account;
import com.ssmbank.entity.AccountQuery;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户业务接口：开户、存款、取款、转账、冻结 / 解冻、分页查询
 */
public interface AccountService {

    /**
     * 客户名下全部账户
     */
    List<Account> listByCustomer(Long customerId);

    /**
     * 客户名下账户总余额
     */
    BigDecimal totalBalance(Long customerId);

    Account getById(Long accountId);

    Account getByAccountNo(String accountNo);

    /**
     * 校验账户归属，返回账户；不属于该客户时抛出业务异常
     */
    Account getOwned(Long accountId, Long customerId);

    /**
     * 开户
     *
     * @param customerId    客户 ID
     * @param accountType   账户类型
     * @param initialAmount 开户存入金额
     * @param branch        开户网点
     * @param operator      操作人（客户登录名或柜员登录名）
     * @return 新开账户
     */
    Account open(Long customerId, String accountType, BigDecimal initialAmount, String branch, String operator);

    /**
     * 存款
     *
     * @param customerId 客户 ID，柜台代办时传 null
     */
    void deposit(Long accountId, BigDecimal amount, String channel, String operator, Long customerId);

    /**
     * 取款
     */
    void withdraw(Long accountId, BigDecimal amount, String channel, String operator, Long customerId);

    /**
     * 转账：转出账户 ID + 对方账号
     */
    void transfer(Long fromAccountId, String toAccountNo, BigDecimal amount,
                  String remark, String operator, Long customerId);

    /**
     * 冻结 / 解冻账户（后台）
     */
    void updateStatus(Long accountId, Integer status);

    /**
     * 后台分页查询账户
     */
    PageResult<Account> page(AccountQuery query);
}
