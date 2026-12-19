<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>柜台业务管理登录 - 东部银行</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="auth-body">
<div class="auth-brand">
    <div class="name">东部银行</div>
    <div class="en">EASTERN  BANK · COUNTER MANAGEMENT</div>
</div>
<div class="auth-wrap">
    <div class="auth-card">
        <h2>柜台业务管理登录</h2>
        <p class="sub">管理员与柜员使用同一入口登录</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <form action="${ctx}/admin/login" method="post">
            <div class="form-item">
                <label>操作员账号</label>
                <input type="text" name="username" value="${username}" placeholder="请输入账号" required maxlength="50">
            </div>
            <div class="form-item">
                <label>登录密码</label>
                <input type="password" name="password" placeholder="请输入密码" required maxlength="20">
            </div>
            <button type="submit" class="btn btn-primary btn-block btn-lg">登录后台</button>
        </form>

        <div class="switch"><a href="${ctx}/login">前往个人网银登录</a></div>
    </div>
</div>
</body>
</html>
