package com.ssmbank.controller;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.common.Result;
import com.ssmbank.entity.Customer;
import com.ssmbank.service.AccountService;
import com.ssmbank.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 前台个人中心：资料维护与密码修改
 */
@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;
    private final AccountService accountService;

    public CustomerController(CustomerService customerService, AccountService accountService) {
        this.customerService = customerService;
        this.accountService = accountService;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Customer customer = currentCustomer(session);
        model.addAttribute("customer", customerService.getById(customer.getId()));
        model.addAttribute("accountCount", accountService.listByCustomer(customer.getId()).size());
        model.addAttribute("totalBalance", accountService.totalBalance(customer.getId()));
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String realName,
                                @RequestParam String phone,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String address,
                                HttpSession session, RedirectAttributes ra) {
        Customer customer = currentCustomer(session);
        try {
            customerService.updateProfile(customer.getId(), realName, phone, email, address);
            Customer fresh = customerService.getById(customer.getId());
            session.setAttribute(Constants.SESSION_CUSTOMER, fresh);
            ra.addFlashAttribute("msg", "个人资料已保存");
            ra.addFlashAttribute("msgType", "success");
        } catch (BusinessException e) {
            ra.addFlashAttribute("msg", e.getMessage());
            ra.addFlashAttribute("msgType", "error");
        }
        return "redirect:/customer/profile";
    }

    /**
     * 修改登录密码（Ajax）
     */
    @PostMapping("/password")
    @ResponseBody
    public Result<Void> changePassword(@RequestParam String oldPassword,
                                       @RequestParam String newPassword,
                                       @RequestParam String confirmPassword,
                                       HttpSession session) {
        Customer customer = currentCustomer(session);
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessException("两次输入的新密码不一致");
        }
        customerService.changePassword(customer.getId(), oldPassword, newPassword);
        return Result.ok("密码修改成功，请重新登录", null);
    }

    private Customer currentCustomer(HttpSession session) {
        Customer customer = (Customer) session.getAttribute(Constants.SESSION_CUSTOMER);
        if (customer == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "登录已过期，请重新登录");
        }
        return customer;
    }
}
