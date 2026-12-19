package com.ssmbank.mapper;

import com.ssmbank.entity.Customer;
import com.ssmbank.entity.CustomerQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 客户数据访问接口
 */
public interface CustomerMapper {

    Customer selectByUsername(@Param("username") String username);

    Customer selectById(@Param("id") Long id);

    int insert(Customer customer);

    /** 登录名是否已存在 */
    int countByUsername(@Param("username") String username);

    /** 身份证号是否已存在 */
    int countByIdCard(@Param("idCard") String idCard);

    int updateProfile(Customer customer);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    long countPage(CustomerQuery query);

    List<Customer> selectPage(CustomerQuery query);

    long countAll();
}
