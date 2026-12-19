package com.ssmbank.controller;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.common.PageResult;
import com.ssmbank.common.Result;
import com.ssmbank.entity.Account;
import com.ssmbank.entity.Customer;
import com.ssmbank.entity.Transaction;
import com.ssmbank.entity.TransactionQuery;
import com.ssmbank.service.AccountService;
import com.ssmbank.service.TransactionService;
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
 * 前台账户管理：账户列表、开户、账户明细、存款 / 取款（Ajax）
 */
@Controller
@RequestMapping("/account")
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    public AccountController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        Customer customer = currentCustomer(session);
        List<Account> accounts = accountService.listByCustomer(customer.getId());
        model.addAttribute("accounts", accounts);
        model.addAttribute("totalBalance", accountService.totalBalance(customer.getId()));
        model.addAttribute("branch", "北京中关村支行");
        return "account-list";
    }

    @GetMapping("/open")
    public String openPage(HttpSession session, Model model) {
        model.addAttribute("branch", "北京中关村支行");
        return "account-open";
    }

    @PostMapping("/open")
    public String open(@RequestParam String accountType,
                       @RequestParam(required = false) BigDecimal initialAmount,
                       @RequestParam(required = false) String branch,
                       HttpSession session, RedirectAttributes ra) {
        Customer customer = currentCustomer(session);
        try {
            Account account = accountService.open(customer.getId(), accountType, initialAmount,
                    branch, customer.getUsername());
            ra.addFlashAttribute("msg", "开户成功，账号 " + account.getAccountNo());
            ra.addFlashAttribute("msgType", "success");
            return "redirect:/account/list";
        } catch (BusinessException e) {
            ra.addFlashAttribute("msg", e.getMessage());
            ra.addFlashAttribute("msgType", "error");
            return "redirect:/account/open";
        }
    }

    @GetMapping("/detail")
    public String detail(@RequestParam Long id,
                         @RequestParam(defaultValue = "1") int pageNum,
                         @RequestParam(required = false) String txnType,
                         HttpSession session, Model model) {
        Customer customer = currentCustomer(session);
        Account account = accountService.getOwned(id, customer.getId());

        TransactionQuery query = new TransactionQuery();
        query.setAccountId(account.getId());
        query.setTxnType(txnType);
        query.setPageNum(pageNum);
        query.setPageSize(10);
        PageResult<Transaction> page = transactionService.page(query);

        model.addAttribute("account", account);
        model.addAttribute("page", page);
        model.addAttribute("txnType", txnType);
        return "account-detail";
    }

    /**
     * 存款（网银模拟入账）
     */
    @PostMapping("/deposit")
    @ResponseBody
    public Result<BigDecimal> deposit(@RequestParam Long accountId,
                                      @RequestParam BigDecimal amount,
                                      HttpSession session) {
        Customer customer = currentCustomer(session);
        accountService.deposit(accountId, amount, "WEB", customer.getUsername(), customer.getId());
        Account account = accountService.getById(accountId);
        return Result.ok("存款成功", account.getBalance());
    }

    /**
     * 取款
     */
    @PostMapping("/withdraw")
    @ResponseBody
    public Result<BigDecimal> withdraw(@RequestParam Long accountId,
                                       @RequestParam BigDecimal amount,
                                       HttpSession session) {
        Customer customer = currentCustomer(session);
        accountService.withdraw(accountId, amount, "WEB", customer.getUsername(), customer.getId());
        Account account = accountService.getById(accountId);
        return Result.ok("取款成功", account.getBalance());
    }

    private Customer currentCustomer(HttpSession session) {
        Customer customer = (Customer) session.getAttribute(Constants.SESSION_CUSTOMER);
        if (customer == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "登录已过期，请重新登录");
        }
        return customer;
    }
}
