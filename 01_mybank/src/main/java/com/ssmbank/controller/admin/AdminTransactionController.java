package com.ssmbank.controller.admin;

import com.ssmbank.common.PageResult;
import com.ssmbank.entity.Transaction;
import com.ssmbank.entity.TransactionQuery;
import com.ssmbank.service.TransactionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 后台交易流水查询
 */
@Controller
@RequestMapping("/admin/txn")
public class AdminTransactionController {

    private final TransactionService transactionService;

    public AdminTransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String txnType,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        TransactionQuery query = new TransactionQuery();
        query.setKeyword(keyword);
        query.setTxnType(txnType);
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setPageNum(pageNum);
        query.setPageSize(15);

        PageResult<Transaction> page = transactionService.page(query);
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("txnType", txnType);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "admin/txn-list";
    }
}
