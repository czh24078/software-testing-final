package com.ssmbank.service.impl;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.common.PageResult;
import com.ssmbank.entity.Customer;
import com.ssmbank.entity.CustomerQuery;
import com.ssmbank.mapper.AccountMapper;
import com.ssmbank.mapper.CustomerMapper;
import com.ssmbank.service.CustomerService;
import com.ssmbank.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 客户业务实现：注册、登录、资料与密码维护、后台客户管理
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final CustomerMapper customerMapper;
    private final AccountMapper accountMapper;

    public CustomerServiceImpl(CustomerMapper customerMapper, AccountMapper accountMapper) {
        this.customerMapper = customerMapper;
        this.accountMapper = accountMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Customer register(String username, String password, String realName,
                             String idCard, String phone, String email) {
        if (!StringUtils.hasText(username) || !username.trim().matches("^[A-Za-z][A-Za-z0-9_]{3,19}$")) {
            throw new BusinessException("登录名需以字母开头，由 4~20 位字母、数字或下划线组成");
        }
        if (!StringUtils.hasText(password) || password.length() < 6 || password.length() > 20) {
            throw new BusinessException("密码长度需为 6~20 位");
        }
        if (!StringUtils.hasText(realName) || realName.trim().length() > 50) {
            throw new BusinessException("请填写真实姓名（不超过 50 个字符）");
        }
        if (!StringUtils.hasText(idCard) || !idCard.trim().matches("^\\d{17}[\\dXx]$")) {
            throw new BusinessException("请填写正确的 18 位身份证号");
        }
        if (!StringUtils.hasText(phone) || !phone.trim().matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("请填写正确的 11 位手机号");
        }
        String name = username.trim();
        if (customerMapper.countByUsername(name) > 0) {
            throw new BusinessException("该登录名已被注册，请更换");
        }
        if (customerMapper.countByIdCard(idCard.trim().toUpperCase()) > 0) {
            throw new BusinessException("该身份证号已注册过网银，请直接登录");
        }

        Customer customer = new Customer();
        customer.setUsername(name);
        customer.setPassword(PasswordUtil.encrypt(password));
        customer.setRealName(realName.trim());
        customer.setIdCard(idCard.trim().toUpperCase());
        customer.setPhone(phone.trim());
        customer.setEmail(StringUtils.hasText(email) ? email.trim() : null);
        customer.setStatus(Constants.CUSTOMER_NORMAL);
        if (customerMapper.insert(customer) <= 0) {
            throw new BusinessException("注册失败，请稍后重试");
        }
        customer.setPassword(null);
        log.info("客户注册成功 username={} id={}", customer.getUsername(), customer.getId());
        return customer;
    }

    @Override
    public Customer login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("请输入登录名和密码");
        }
        Customer customer = customerMapper.selectByUsername(username.trim());
        if (customer == null || !PasswordUtil.matches(password, customer.getPassword())) {
            throw new BusinessException("登录名或密码错误");
        }
        if (customer.getStatus() == null || customer.getStatus() != Constants.CUSTOMER_NORMAL) {
            throw new BusinessException("账号已被冻结，请联系开户网点处理");
        }
        customer.setPassword(null);
        return customer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long customerId, String realName, String phone, String email, String address) {
        Customer customer = getById(customerId);
        if (!StringUtils.hasText(realName)) {
            throw new BusinessException("请填写真实姓名");
        }
        if (!StringUtils.hasText(phone) || !phone.trim().matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("请填写正确的 11 位手机号");
        }
        Customer update = new Customer();
        update.setId(customer.getId());
        update.setRealName(realName.trim());
        update.setPhone(phone.trim());
        update.setEmail(StringUtils.hasText(email) ? email.trim() : null);
        update.setAddress(StringUtils.hasText(address) ? address.trim() : null);
        if (customerMapper.updateProfile(update) <= 0) {
            throw new BusinessException("资料保存失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long customerId, String oldPassword, String newPassword) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        if (!PasswordUtil.matches(oldPassword, customer.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BusinessException("新密码长度需为 6~20 位");
        }
        if (newPassword.equals(oldPassword)) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        if (customerMapper.updatePassword(customerId, PasswordUtil.encrypt(newPassword)) <= 0) {
            throw new BusinessException("密码修改失败，请稍后重试");
        }
    }

    @Override
    public Customer getById(Long customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        customer.setPassword(null);
        return customer;
    }

    @Override
    public PageResult<Customer> page(CustomerQuery query) {
        CustomerQuery q = normalize(query);
        long total = customerMapper.countPage(q);
        List<Customer> list = total == 0 ? List.of() : customerMapper.selectPage(q);
        return PageResult.of(q.getPageNum(), q.getPageSize(), total, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long customerId, Integer status) {
        if (status == null || (status != Constants.CUSTOMER_NORMAL && status != Constants.CUSTOMER_FROZEN)) {
            throw new BusinessException("客户状态不合法");
        }
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        if (status.equals(customer.getStatus())) {
            throw new BusinessException("客户当前已处于该状态");
        }
        if (customerMapper.updateStatus(customerId, status) <= 0) {
            throw new BusinessException("状态变更失败，请稍后重试");
        }
    }

    @Override
    public BigDecimal totalBalance(Long customerId) {
        BigDecimal total = accountMapper.sumBalanceByCustomer(customerId);
        return total == null ? BigDecimal.ZERO : total;
    }

    private CustomerQuery normalize(CustomerQuery query) {
        CustomerQuery q = query == null ? new CustomerQuery() : query;
        if (q.getPageNum() <= 0) {
            q.setPageNum(1);
        }
        if (q.getPageSize() <= 0) {
            q.setPageSize(10);
        }
        if (q.getPageSize() > 100) {
            q.setPageSize(100);
        }
        if (q.getKeyword() != null) {
            q.setKeyword(q.getKeyword().trim());
        }
        return q;
    }
}
