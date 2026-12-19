<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="profile"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>个人中心 - 东部银行个人网银</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/shop-header.jsp" %>

<div class="wrap">
    <c:if test="${not empty msg}">
        <div class="alert ${msgType == 'error' ? 'alert-error' : 'alert-success'}">${msg}</div>
    </c:if>

    <div class="section-title" style="margin-top:0">
        <h2>个人中心</h2>
        <span class="text-muted" style="font-size:13px">注册时间 ${customer.createdAtText}</span>
    </div>

    <div class="grid-2">
        <div class="panel">
            <div class="panel-title">个人资料</div>
            <form action="${ctx}/customer/profile" method="post">
                <div class="form-row">
                    <div class="form-item">
                        <label>登录名</label>
                        <input type="text" value="${customer.username}" readonly>
                    </div>
                    <div class="form-item">
                        <label>身份证号</label>
                        <input type="text" value="${customer.idCardMask}" readonly>
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-item">
                        <label>真实姓名</label>
                        <input type="text" name="realName" value="${customer.realName}" required maxlength="50">
                    </div>
                    <div class="form-item">
                        <label>手机号</label>
                        <input type="text" name="phone" value="${customer.phone}" required maxlength="11">
                    </div>
                </div>
                <div class="form-item mb-16">
                    <label>电子邮箱</label>
                    <input type="text" name="email" value="${customer.email}" maxlength="100">
                </div>
                <div class="form-item mb-16">
                    <label>联系地址</label>
                    <input type="text" name="address" value="${customer.address}" maxlength="200">
                </div>
                <button type="submit" class="btn btn-primary">保存资料</button>
            </form>

            <div class="panel-title" style="margin-top:26px">修改登录密码</div>
            <form id="pwdForm" onsubmit="return Bank.changePassword(event)">
                <div class="form-row">
                    <div class="form-item">
                        <label>原密码</label>
                        <input type="password" name="oldPassword" required maxlength="20">
                    </div>
                    <div class="form-item">
                        <label>新密码</label>
                        <input type="password" name="newPassword" required maxlength="20">
                    </div>
                    <div class="form-item">
                        <label>确认新密码</label>
                        <input type="password" name="confirmPassword" required maxlength="20">
                    </div>
                </div>
                <button type="submit" class="btn btn-outline">修改密码</button>
                <span class="form-tip">修改成功后需要重新登录</span>
            </form>
        </div>

        <div class="panel">
            <div class="panel-title">账户概览</div>
            <div class="info-grid" style="grid-template-columns:120px 1fr">
                <span>名下账户数</span><b>${accountCount} 个</b>
                <span>账户总余额</span><b style="color:var(--primary);font-size:16px">¥ <fmt:formatNumber value="${totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></b>
                <span>账户状态</span><b><span class="badge ${customer.status == 1 ? 'badge-green' : 'badge-red'}">${customer.statusText}</span></b>
                <span>手机号</span><b>${customer.phone}</b>
                <span>电子邮箱</span><b>${empty customer.email ? '未填写' : customer.email}</b>
                <span>联系地址</span><b>${empty customer.address ? '未填写' : customer.address}</b>
            </div>
            <div class="mt-16" style="display:flex;gap:10px;flex-wrap:wrap">
                <a class="btn btn-outline btn-sm" href="${ctx}/account/list">账户管理</a>
                <a class="btn btn-outline btn-sm" href="${ctx}/txn/list">交易明细</a>
                <a class="btn btn-outline btn-sm" href="${ctx}/loan/list">我的贷款</a>
                <a class="btn btn-outline btn-sm" href="${ctx}/logout">退出登录</a>
            </div>
            <div class="demo-tip">
                安全提示：请勿将网银密码告知他人；本演示环境密码采用 SHA-256 加盐摘要存储。
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/shop-footer.jsp" %>
