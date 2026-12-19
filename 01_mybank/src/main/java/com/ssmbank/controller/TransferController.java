package com.ssmbank.controller;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.common.Result;
import com.ssmbank.entity.Customer;
import com.ssmbank.service.AccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.math.BigDecimal;

/**
 * 前台转账
 */
@Controller
@RequestMapping("/transfer")
public class TransferController {

    private final AccountService accountService;

    public TransferController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public String page(HttpSession session, Model model) {
        Customer customer = currentCustomer(session);
        model.addAttribute("accounts", accountService.listByCustomer(customer.getId()));
        model.addAttribute("limit", Constants.TRANSFER_LIMIT);
        return "transfer";
    }

    /**
     * 提交转账（Ajax）
     */
    @PostMapping("/submit")
    @ResponseBody
    public Result<Void> submit(@RequestParam Long fromAccountId,
                               @RequestParam String toAccountNo,
                               @RequestParam BigDecimal amount,
                               @RequestParam(required = false) String remark,
                               HttpSession session) {
        Customer customer = currentCustomer(session);
        accountService.transfer(fromAccountId, toAccountNo, amount, remark,
                customer.getUsername(), customer.getId());
        return Result.ok("转账成功", null);
    }

    private Customer currentCustomer(HttpSession session) {
        Customer customer = (Customer) session.getAttribute(Constants.SESSION_CUSTOMER);
        if (customer == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "登录已过期，请重新登录");
        }
        return customer;
    }
}
