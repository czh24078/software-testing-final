package com.ssmbank.controller.admin;

import com.ssmbank.entity.DashboardStat;
import com.ssmbank.entity.Transaction;
import com.ssmbank.service.LoanService;
import com.ssmbank.service.StatsService;
import com.ssmbank.service.TransactionService;
import com.ssmbank.entity.LoanQuery;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 后台数据看板
 */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final StatsService statsService;
    private final TransactionService transactionService;
    private final LoanService loanService;

    public AdminDashboardController(StatsService statsService, TransactionService transactionService,
                                    LoanService loanService) {
        this.statsService = statsService;
        this.transactionService = transactionService;
        this.loanService = loanService;
    }

    @GetMapping({"", "/", "/index"})
    public String index(Model model) {
        DashboardStat stat = statsService.dashboard();
        List<Transaction> recentTxns = transactionService.recent(8);

        LoanQuery loanQuery = new LoanQuery();
        loanQuery.setStatus(0);
        loanQuery.setPageSize(5);

        model.addAttribute("stat", stat);
        model.addAttribute("recentTxns", recentTxns);
        model.addAttribute("pendingLoans", loanService.page(loanQuery).getList());
        return "admin/index";
    }
}
