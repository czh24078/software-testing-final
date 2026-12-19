package com.ssmbank.service;

import com.ssmbank.entity.Admin;

/**
 * 管理员 / 柜员业务接口
 */
public interface AdminService {

    /**
     * 后台登录：账号密码校验通过返回管理员对象，否则抛出业务异常
     */
    Admin login(String username, String password);
}
