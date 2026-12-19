package com.ssmbank.mapper;

import com.ssmbank.entity.Admin;
import org.apache.ibatis.annotations.Param;

/**
 * 管理员 / 柜员数据访问接口
 */
public interface AdminMapper {

    /**
     * 按登录账号查询
     */
    Admin selectByUsername(@Param("username") String username);
}
