package com.ssmbank.interceptor;

import com.ssmbank.common.Constants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 前台个人网银登录拦截器：未登录时跳转登录页，并记录原始访问地址
 */
public class CustomerInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        if (session.getAttribute(Constants.SESSION_CUSTOMER) != null) {
            return true;
        }
        if (isAjax(request)) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\",\"data\":null}");
            return false;
        }
        // 记录原始访问路径（含查询串），登录成功后回跳
        String uri = request.getRequestURI().substring(request.getContextPath().length());
        String query = request.getQueryString();
        String target = query == null ? uri : uri + "?" + query;
        response.sendRedirect(request.getContextPath() + "/login?redirect="
                + java.net.URLEncoder.encode(target, java.nio.charset.StandardCharsets.UTF_8));
        return false;
    }

    private boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
                || (request.getHeader("Accept") != null && request.getHeader("Accept").contains("application/json"));
    }
}
