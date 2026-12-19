package com.ssmbank.controller;

import com.ssmbank.common.Constants;
import com.ssmbank.entity.Account;
import com.ssmbank.entity.Customer;
import com.ssmbank.entity.Loan;
import com.ssmbank.entity.Transaction;
import com.ssmbank.entity.TransactionQuery;
import com.ssmbank.service.AccountService;
import com.ssmbank.service.LoanService;
import com.ssmbank.service.TransactionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

/**
 * 前台首页（个人网银资产概览）
 */
@Controller
public class HomeController {

    private final AccountService accountService;
    private final TransactionService transactionService;
    private final LoanService loanService;

    public HomeController(AccountService accountService, TransactionService transactionService,
                          LoanService loanService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.loanService = loanService;
    }

    @GetMapping({"/", ""})
    public String root() {
        return "redirect:/index";
    }

    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        Customer customer = (Customer) session.getAttribute(Constants.SESSION_CUSTOMER);
        List<Account> accounts = accountService.listByCustomer(customer.getId());
        BigDecimal totalBalance = accountService.totalBalance(customer.getId());

        TransactionQuery query = new TransactionQuery();
        query.setCustomerId(customer.getId());
        query.setPageSize(6);
        List<Transaction> recentTxns = transactionService.page(query).getList();

        List<Loan> loans = loanService.listByCustomer(customer.getId());
        BigDecimal loanDebt = BigDecimal.ZERO;
        long repaying = 0;
        for (Loan loan : loans) {
            if (loan.getStatus() != null && loan.getStatus() == Constants.LOAN_APPROVED) {
                loanDebt = loanDebt.add(loan.getRemaining());
                repaying++;
            }
        }

        model.addAttribute("accounts", accounts);
        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("recentTxns", recentTxns);
        model.addAttribute("repayingLoanCount", repaying);
        model.addAttribute("loanDebt", loanDebt);
        return "home";
    }
}
