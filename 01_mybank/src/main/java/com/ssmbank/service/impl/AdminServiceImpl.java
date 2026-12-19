package com.ssmbank.service.impl;

import com.ssmbank.common.BusinessException;
import com.ssmbank.entity.Admin;
import com.ssmbank.mapper.AdminMapper;
import com.ssmbank.service.AdminService;
import com.ssmbank.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 管理员 / 柜员登录业务实现
 */
@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final AdminMapper adminMapper;

    public AdminServiceImpl(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    @Override
    public Admin login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("请输入账号和密码");
        }
        Admin admin = adminMapper.selectByUsername(username.trim());
        if (admin == null || !PasswordUtil.matches(password, admin.getPassword())) {
            log.info("后台登录失败 username={}", username);
            throw new BusinessException("账号或密码错误");
        }
        // 查询结果中不保留密码摘要
        admin.setPassword(null);
        log.info("后台登录成功 username={} role={}", admin.getUsername(), admin.getRole());
        return admin;
    }
}
