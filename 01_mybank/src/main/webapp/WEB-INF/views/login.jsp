<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>个人网银登录 - 东部银行</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="auth-body">
<div class="auth-brand">
    <div class="name">东部银行</div>
    <div class="en">EASTERN  BANK · PERSONAL E-BANKING</div>
</div>
<div class="auth-wrap">
    <div class="auth-card">
        <h2>个人网银登录</h2>
        <p class="sub">请输入网银登录名与登录密码</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <c:if test="${not empty msg}">
            <div class="alert alert-success">${msg}</div>
        </c:if>

        <form action="${ctx}/login" method="post">
            <input type="hidden" name="redirect" value="${redirect}">
            <div class="form-item">
                <label>登录名</label>
                <input type="text" name="username" value="${username}" placeholder="请输入网银登录名" required maxlength="20">
            </div>
            <div class="form-item">
                <label>登录密码</label>
                <input type="password" name="password" placeholder="请输入登录密码" required maxlength="20">
            </div>
            <button type="submit" class="btn btn-primary btn-block btn-lg">登 录</button>
        </form>

        <div class="switch">还没有网银账号？<a href="${ctx}/register">立即注册</a></div>
        <div class="demo-tip">
            <a href="${ctx}/admin/login">系统后台登录</a>
        </div>
    </div>
</div>
</body>
</html>
