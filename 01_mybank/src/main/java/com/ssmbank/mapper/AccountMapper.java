package com.ssmbank.mapper;

import com.ssmbank.entity.Account;
import com.ssmbank.entity.AccountQuery;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户数据访问接口
 */
public interface AccountMapper {

    int insert(Account account);

    Account selectById(@Param("id") Long id);

    /** 加行锁查询账户，用于转账 / 存取款等资金操作 */
    Account selectByIdForUpdate(@Param("id") Long id);

    Account selectByAccountNo(@Param("accountNo") String accountNo);

    Account selectByAccountNoForUpdate(@Param("accountNo") String accountNo);

    /** 账号是否已存在（开户时校验唯一性） */
    int countByAccountNo(@Param("accountNo") String accountNo);

    List<Account> selectByCustomerId(@Param("customerId") Long customerId);

    long countPage(AccountQuery query);

    List<Account> selectPage(AccountQuery query);

    /** 直接置为指定余额 */
    int updateBalance(@Param("id") Long id, @Param("balance") BigDecimal balance);

    /** 余额增加（带余额非负保护） */
    int addBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /** 余额扣减（仅当余额充足时成功） */
    int subBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    BigDecimal sumBalance();

    BigDecimal sumBalanceByCustomer(@Param("customerId") Long customerId);

    long countAll();

    long countByStatus(@Param("status") Integer status);
}
