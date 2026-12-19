<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="account"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>账户管理 - 东部银行个人网银</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/shop-header.jsp" %>

<div class="wrap">
    <c:if test="${not empty msg}">
        <div class="alert ${msgType == 'error' ? 'alert-error' : 'alert-success'}">${msg}</div>
    </c:if>

    <div class="hero-balance" style="padding:22px 26px">
        <div>
            <div class="label">账户总余额（元）</div>
            <div class="amount"><small>¥</small><fmt:formatNumber value="${totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></div>
            <div class="meta">共 ${fn:length(accounts)} 个账户</div>
        </div>
        <div class="hero-side" style="margin-left:auto">
            <a class="btn btn-gold" href="${ctx}/account/open">+ 开立新账户</a>
        </div>
    </div>

    <div class="section-title">
        <h2>账户列表</h2>
        <span class="text-muted" style="font-size:13px">单笔取款上限 20,000 元 · 单笔转账上限 50,000 元</span>
    </div>

    <div class="card flush">
        <table class="data-table">
            <thead>
            <tr>
                <th style="width:170px">账号</th>
                <th style="width:110px">账户类型</th>
                <th style="width:80px">状态</th>
                <th style="width:130px" class="text-right">余额（元）</th>
                <th>开户网点</th>
                <th style="width:230px">快捷存取</th>
                <th style="width:130px">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${accounts}" var="a">
                <tr>
                    <td class="mono">${a.accountNo}</td>
                    <td>${a.typeText}</td>
                    <td>
                        <span class="badge ${a.status == 1 ? 'badge-green' : (a.status == 0 ? 'badge-red' : 'badge-gray')}">${a.statusText}</span>
                    </td>
                    <td class="text-right"><b><fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></b></td>
                    <td class="text-muted">${a.branch}<br><span style="font-size:12px">${a.openTimeText}</span></td>
                    <td>
                        <c:choose>
                            <c:when test="${a.status == 1}">
                                <div style="display:flex;gap:6px;align-items:center">
                                    <input id="amt-${a.id}" type="number" step="0.01" min="0.01"
                                           placeholder="金额" style="width:96px;padding:6px 8px;border:1px solid var(--border);border-radius:6px">
                                    <button class="btn btn-primary btn-sm" onclick="Bank.deposit(${a.id})">存入</button>
                                    <button class="btn btn-outline btn-sm" onclick="Bank.withdraw(${a.id})">取出</button>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <span class="text-muted" style="font-size:12px">账户状态异常，暂不可交易</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <div class="table-actions">
                            <a class="btn btn-outline btn-sm" href="${ctx}/account/detail?id=${a.id}">明细</a>
                            <a class="btn btn-outline btn-sm" href="${ctx}/transfer">转账</a>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty accounts}">
                <tr><td colspan="7" class="text-muted" style="text-align:center;padding:30px">暂无账户，请先在线开户</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/shop-footer.jsp" %>
