package com.ssmbank.controller;

import com.ssmbank.common.BusinessException;
import com.ssmbank.common.Constants;
import com.ssmbank.entity.Customer;
import com.ssmbank.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 前台登录 / 注册 / 退出
 */
@Controller
public class AuthController {

    private final CustomerService customerService;

    public AuthController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect,
                            HttpSession session, Model model) {
        if (session.getAttribute(Constants.SESSION_CUSTOMER) != null) {
            return "redirect:/index";
        }
        model.addAttribute("redirect", redirect);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam(required = false) String redirect,
                        HttpSession session, Model model) {
        try {
            Customer customer = customerService.login(username, password);
            session.setAttribute(Constants.SESSION_CUSTOMER, customer);
            return "redirect:" + safeRedirect(redirect);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("redirect", redirect);
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute(Constants.SESSION_CUSTOMER) != null) {
            return "redirect:/index";
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           @RequestParam String realName,
                           @RequestParam String idCard,
                           @RequestParam String phone,
                           @RequestParam(required = false) String email,
                           Model model, RedirectAttributes ra) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "两次输入的密码不一致");
            model.addAttribute("username", username);
            model.addAttribute("realName", realName);
            model.addAttribute("idCard", idCard);
            model.addAttribute("phone", phone);
            model.addAttribute("email", email);
            return "register";
        }
        try {
            customerService.register(username, password, realName, idCard, phone, email);
            ra.addFlashAttribute("msg", "注册成功，请使用新账号登录");
            ra.addFlashAttribute("msgType", "success");
            return "redirect:/login";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("realName", realName);
            model.addAttribute("idCard", idCard);
            model.addAttribute("phone", phone);
            model.addAttribute("email", email);
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(Constants.SESSION_CUSTOMER);
        session.invalidate();
        return "redirect:/login";
    }

    /**
     * 仅允许站内相对路径回跳，防止开放重定向
     */
    private String safeRedirect(String redirect) {
        if (redirect == null || redirect.isBlank()
                || !redirect.startsWith("/") || redirect.startsWith("//")) {
            return "/index";
        }
        return redirect;
    }
}
