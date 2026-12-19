<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册个人网银 - 东部银行</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="auth-body">
<div class="auth-brand">
    <div class="name">东部银行</div>
    <div class="en">EASTERN  BANK · PERSONAL E-BANKING</div>
</div>
<div class="auth-wrap">
    <div class="auth-card" style="width:520px">
        <h2>注册个人网银</h2>
        <p class="sub">请填写真实身份信息，注册后可在线开户与办理业务</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <form action="${ctx}/register" method="post">
            <div class="form-row">
                <div class="form-item">
                    <label>登录名</label>
                    <input type="text" name="username" value="${username}" placeholder="字母开头 4~20 位" required maxlength="20">
                </div>
                <div class="form-item">
                    <label>真实姓名</label>
                    <input type="text" name="realName" value="${realName}" placeholder="与身份证一致" required maxlength="50">
                </div>
            </div>
            <div class="form-row">
                <div class="form-item">
                    <label>登录密码</label>
                    <input type="password" name="password" placeholder="6~20 位" required maxlength="20">
                </div>
                <div class="form-item">
                    <label>确认密码</label>
                    <input type="password" name="confirmPassword" placeholder="再次输入密码" required maxlength="20">
                </div>
            </div>
            <div class="form-row">
                <div class="form-item">
                    <label>身份证号</label>
                    <input type="text" name="idCard" value="${idCard}" placeholder="18 位身份证号" required maxlength="18">
                </div>
                <div class="form-item">
                    <label>手机号</label>
                    <input type="text" name="phone" value="${phone}" placeholder="11 位手机号" required maxlength="11">
                </div>
            </div>
            <div class="form-item">
                <label>电子邮箱（选填）</label>
                <input type="text" name="email" value="${email}" placeholder="用于接收业务通知" maxlength="100">
            </div>
            <button type="submit" class="btn btn-primary btn-block btn-lg">提交注册</button>
        </form>

        <div class="switch">已有网银账号？<a href="${ctx}/login">返回登录</a></div>
        <div class="demo-tip">注册信息仅用于本地演示，不会上传任何外部服务器。</div>
    </div>
</div>
</body>
</html>
