package com.ssmbank.controller.admin;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.PageResult;
import com.ssmbank.common.Result;
import com.ssmbank.entity.Admin;
import com.ssmbank.entity.Loan;
import com.ssmbank.entity.LoanQuery;
import com.ssmbank.service.LoanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 后台贷款审批
 */
@Controller
@RequestMapping("/admin/loan")
public class AdminLoanController {

    private final LoanService loanService;

    public AdminLoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        LoanQuery query = new LoanQuery();
        query.setKeyword(keyword);
        query.setStatus(status);
        query.setPageNum(pageNum);
        query.setPageSize(10);

        PageResult<Loan> page = loanService.page(query);
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "admin/loan-list";
    }

    /**
     * 审批通过并放款（Ajax）
     */
    @PostMapping("/approve")
    @ResponseBody
    public Result<Void> approve(@RequestParam Long id,
                                @RequestParam(required = false) String remark,
                                HttpSession session) {
        loanService.approve(id, currentAdmin(session).getUsername(), remark);
        return Result.ok("审批通过，贷款已放款", null);
    }

    /**
     * 拒绝贷款申请（Ajax）
     */
    @PostMapping("/reject")
    @ResponseBody
    public Result<Void> reject(@RequestParam Long id,
                               @RequestParam(required = false) String remark,
                               HttpSession session) {
        loanService.reject(id, currentAdmin(session).getUsername(), remark);
        return Result.ok("已拒绝该贷款申请", null);
    }

    private Admin currentAdmin(HttpSession session) {
        Admin admin = (Admin) session.getAttribute(com.ssmbank.common.Constants.SESSION_ADMIN);
        if (admin == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "登录已过期，请重新登录");
        }
        return admin;
    }
}
