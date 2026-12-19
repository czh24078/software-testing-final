package com.ssmbank.common;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * 全局异常处理器：
 * 1. Ajax 请求返回统一 JSON 响应；
 * 2. 普通页面请求渲染错误页，避免向用户暴露堆栈信息。
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常（余额不足、账户冻结、参数非法等）
     */
    @ExceptionHandler(BusinessException.class)
    public Object handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常 URI={} message={}", request.getRequestURI(), e.getMessage());
        if (isAjaxRequest(request)) {
            return ResponseEntity.ok(Result.error(e.getCode(), e.getMessage()));
        }
        return errorView(e.getCode(), e.getMessage(), request);
    }

    /**
     * 未捕获的其它异常
     */
    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常 URI=" + request.getRequestURI(), e);
        String message = "系统繁忙，请稍后重试";
        if (isAjaxRequest(request)) {
            return ResponseEntity.ok(Result.error(Result.CODE_FAIL, message));
        }
        return errorView(Result.CODE_FAIL, message, request);
    }

    private ModelAndView errorView(int code, String message, HttpServletRequest request) {
        ModelAndView mv = new ModelAndView("common/error");
        mv.addObject("code", code);
        mv.addObject("message", message);
        mv.addObject("uri", request.getRequestURI());
        return mv;
    }

    /**
     * 判断是否为 Ajax / JSON 请求
     */
    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json");
    }
}
