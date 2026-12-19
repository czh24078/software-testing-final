<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="account"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>在线开户 - 东部银行个人网银</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/shop-header.jsp" %>

<div class="wrap">
    <c:if test="${not empty msg}">
        <div class="alert ${msgType == 'error' ? 'alert-error' : 'alert-success'}">${msg}</div>
    </c:if>

    <div class="panel" style="max-width:720px;margin:0 auto">
        <div class="panel-title">在线开立账户</div>
        <form action="${ctx}/account/open" method="post">
            <div class="form-item mb-16">
                <label>账户类型</label>
                <select name="accountType" required>
                    <option value="CHECKING">活期一本通（随存随取，适合日常收支）</option>
                    <option value="SAVINGS">储蓄账户（利率略高，适合储蓄）</option>
                    <option value="FIXED">定期存款（期限固定，到期支取）</option>
                </select>
            </div>
            <div class="form-row">
                <div class="form-item">
                    <label>开户存入金额（元）</label>
                    <input type="number" name="initialAmount" step="0.01" min="0" max="100000" value="0.00">
                    <span class="form-tip">可填 0 表示先开户后存入，单笔上限 100,000 元</span>
                </div>
                <div class="form-item">
                    <label>开户网点</label>
                    <input type="text" name="branch" value="${branch}" readonly>
                    <span class="form-tip">网银开户统一归属所选网点</span>
                </div>
            </div>
            <div class="demo-tip">
                开户须知：<br>
                1. 同一客户可开立多个账户，账户类型可重复；<br>
                2. 开户成功后系统自动生成 16 位银行卡号（6222 开头）；<br>
                3. 开户存入金额大于 0 时将自动生成一笔「开户存入」流水。
            </div>
            <div class="mt-16">
                <button type="submit" class="btn btn-primary btn-lg">确认开户</button>
                <a class="btn btn-outline btn-lg" href="${ctx}/account/list">返回账户列表</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/shop-footer.jsp" %>
