package com.ssmbank.controller.admin;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.PageResult;
import com.ssmbank.common.Result;
import com.ssmbank.entity.Account;
import com.ssmbank.entity.AccountQuery;
import com.ssmbank.entity.Admin;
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
 * 后台账户管理：账户查询、冻结 / 解冻、柜台存取款
 */
@Controller
@RequestMapping("/admin/account")
public class AdminAccountController {

    private final AccountService accountService;

    public AdminAccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String accountType,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        AccountQuery query = new AccountQuery();
        query.setKeyword(keyword);
        query.setAccountType(accountType);
        query.setStatus(status);
        query.setPageNum(pageNum);
        query.setPageSize(10);

        PageResult<Account> page = accountService.page(query);
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("accountType", accountType);
        model.addAttribute("status", status);
        return "admin/account-list";
    }

    /**
     * 冻结 / 解冻账户（Ajax）
     */
    @PostMapping("/status")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        accountService.updateStatus(id, status);
        return Result.ok();
    }

    /**
     * 柜台存款（Ajax）：按账号入账
     */
    @PostMapping("/deposit")
    @ResponseBody
    public Result<BigDecimal> deposit(@RequestParam String accountNo, @RequestParam BigDecimal amount,
                                      HttpSession session) {
        Account account = accountService.getByAccountNo(accountNo);
        Admin admin = currentAdmin(session);
        accountService.deposit(account.getId(), amount, "COUNTER", admin.getUsername(), null);
        return Result.ok("存款成功", accountService.getById(account.getId()).getBalance());
    }

    /**
     * 柜台取款（Ajax）：按账号出账
     */
    @PostMapping("/withdraw")
    @ResponseBody
    public Result<BigDecimal> withdraw(@RequestParam String accountNo, @RequestParam BigDecimal amount,
                                       HttpSession session) {
        Account account = accountService.getByAccountNo(accountNo);
        Admin admin = currentAdmin(session);
        accountService.withdraw(account.getId(), amount, "COUNTER", admin.getUsername(), null);
        return Result.ok("取款成功", accountService.getById(account.getId()).getBalance());
    }

    /**
     * 查询账户余额（Ajax，柜台业务辅助）
     */
    @GetMapping("/query")
    @ResponseBody
    public Result<Account> query(@RequestParam String accountNo) {
        return Result.ok(accountService.getByAccountNo(accountNo));
    }

    private Admin currentAdmin(HttpSession session) {
        Admin admin = (Admin) session.getAttribute(com.ssmbank.common.Constants.SESSION_ADMIN);
        if (admin == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "登录已过期，请重新登录");
        }
        return admin;
    }
}
