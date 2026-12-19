package com.ssmbank.controller;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.entity.Account;
import com.ssmbank.entity.Customer;
import com.ssmbank.entity.Transaction;
import com.ssmbank.entity.TransactionQuery;
import com.ssmbank.common.PageResult;
import com.ssmbank.service.AccountService;
import com.ssmbank.service.TransactionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 前台交易流水查询
 */
@Controller
@RequestMapping("/txn")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountService accountService;

    public TransactionController(TransactionService transactionService, AccountService accountService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) Long accountId,
                       @RequestParam(required = false) String txnType,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate,
                       @RequestParam(defaultValue = "1") int pageNum,
                       HttpSession session, Model model) {
        Customer customer = currentCustomer(session);
        List<Account> accounts = accountService.listByCustomer(customer.getId());
        if (accountId != null) {
            accountService.getOwned(accountId, customer.getId());
        }

        TransactionQuery query = new TransactionQuery();
        query.setCustomerId(customer.getId());
        query.setAccountId(accountId);
        query.setTxnType(txnType);
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setPageNum(pageNum);
        query.setPageSize(15);
        PageResult<Transaction> page = transactionService.page(query);

        model.addAttribute("page", page);
        model.addAttribute("accounts", accounts);
        model.addAttribute("accountId", accountId);
        model.addAttribute("txnType", txnType);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "txn-list";
    }

    private Customer currentCustomer(HttpSession session) {
        Customer customer = (Customer) session.getAttribute(Constants.SESSION_CUSTOMER);
        if (customer == null) {
            throw new BusinessException(com.ssmbank.common.Result.CODE_UNAUTHORIZED, "登录已过期，请重新登录");
        }
        return customer;
    }
}
