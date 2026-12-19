package com.ssmbank.controller.admin;

import com.ssmbank.common.PageResult;
import com.ssmbank.common.Result;
import com.ssmbank.entity.Customer;
import com.ssmbank.entity.CustomerQuery;
import com.ssmbank.service.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 后台客户管理
 */
@Controller
@RequestMapping("/admin/customer")
public class AdminCustomerController {

    private final CustomerService customerService;

    public AdminCustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        CustomerQuery query = new CustomerQuery();
        query.setKeyword(keyword);
        query.setStatus(status);
        query.setPageNum(pageNum);
        query.setPageSize(10);

        PageResult<Customer> page = customerService.page(query);
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "admin/customer-list";
    }

    /**
     * 冻结 / 解冻客户（Ajax）
     */
    @PostMapping("/status")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        customerService.updateStatus(id, status);
        return Result.ok();
    }
}
