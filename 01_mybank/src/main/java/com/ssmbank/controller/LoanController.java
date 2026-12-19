package com.ssmbank.controller;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.common.Result;
import com.ssmbank.entity.Account;
import com.ssmbank.entity.Customer;
import com.ssmbank.entity.Loan;
import com.ssmbank.service.AccountService;
import com.ssmbank.service.LoanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/**
 * 前台贷款：申请、列表、还款
 */
@Controller
@RequestMapping("/loan")
public class LoanController {

    private final LoanService loanService;
    private final AccountService accountService;

    public LoanController(LoanService loanService, AccountService accountService) {
        this.loanService = loanService;
        this.accountService = accountService;
    }

    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        Customer customer = currentCustomer(session);
        List<Loan> loans = loanService.listByCustomer(customer.getId());
        model.addAttribute("loans", loans);
        return "loan-list";
    }

    @GetMapping("/apply")
    public String applyPage(HttpSession session, Model model) {
        Customer customer = currentCustomer(session);
        List<Account> accounts = accountService.listByCustomer(customer.getId());
        model.addAttribute("accounts", accounts);
        model.addAttribute("loanMin", Constants.LOAN_MIN);
        model.addAttribute("loanMax", Constants.LOAN_MAX);
        return "loan-apply";
    }

    @PostMapping("/apply")
    public String apply(@RequestParam Long accountId,
                        @RequestParam BigDecimal amount,
                        @RequestParam Integer termMonths,
                        @RequestParam String purpose,
                        HttpSession session, RedirectAttributes ra) {
        Customer customer = currentCustomer(session);
        try {
            loanService.apply(customer.getId(), accountId, amount, termMonths, purpose);
            ra.addFlashAttribute("msg", "贷款申请已提交，请等待柜员审批");
            ra.addFlashAttribute("msgType", "success");
            return "redirect:/loan/list";
        } catch (BusinessException e) {
            ra.addFlashAttribute("msg", e.getMessage());
            ra.addFlashAttribute("msgType", "error");
            return "redirect:/loan/apply";
        }
    }

    /**
     * 还款（Ajax）
     */
    @PostMapping("/repay")
    @ResponseBody
    public Result<Void> repay(@RequestParam Long loanId, @RequestParam BigDecimal amount,
                              HttpSession session) {
        Customer customer = currentCustomer(session);
        loanService.repay(loanId, customer.getId(), amount);
        return Result.ok("还款成功", null);
    }

    private Customer currentCustomer(HttpSession session) {
        Customer customer = (Customer) session.getAttribute(Constants.SESSION_CUSTOMER);
        if (customer == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "登录已过期，请重新登录");
        }
        return customer;
    }
}
