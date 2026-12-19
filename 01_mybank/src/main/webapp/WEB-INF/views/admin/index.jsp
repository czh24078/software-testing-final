<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="dashboard"/>
<c:set var="pageTitle" value="数据看板"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>数据看板 - 东部银行柜台管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="admin-body">
<%@ include file="/WEB-INF/views/common/admin-header.jsp" %>

<div class="stat-grid">
    <div class="stat-card">
        <div class="label">存款余额合计</div>
        <div class="value">¥<fmt:formatNumber value="${stat.totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></div>
    </div>
    <div class="stat-card gold">
        <div class="label">贷款余额（未结清）</div>
        <div class="value">¥<fmt:formatNumber value="${stat.loanOutstanding}" minFractionDigits="2" maxFractionDigits="2"/></div>
    </div>
    <div class="stat-card green">
        <div class="label">客户 / 账户总数</div>
        <div class="value">${stat.customerCount}<small>户</small> / ${stat.accountCount}<small>户</small></div>
    </div>
    <div class="stat-card red">
        <div class="label">待审批贷款 / 冻结账户</div>
        <div class="value">${stat.pendingLoanCount}<small>笔</small> / ${stat.frozenAccountCount}<small>户</small></div>
    </div>
</div>

<div class="grid-2">
    <div class="card flush">
        <div class="card-head" style="padding:16px 20px 0">
            <h3>最近交易流水</h3>
            <span class="text-muted" style="font-size:13px">今日交易 ${stat.todayTxnCount} 笔 · ¥<fmt:formatNumber value="${stat.todayTxnAmount}" minFractionDigits="2" maxFractionDigits="2"/></span>
        </div>
        <table class="data-table">
            <thead>
            <tr>
                <th style="width:150px">时间</th>
                <th>客户</th>
                <th style="width:150px">账号</th>
                <th style="width:100px">类型</th>
                <th style="width:110px" class="text-right">金额</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${recentTxns}" var="t">
                <tr>
                    <td class="text-muted" style="font-size:12px">${t.createdAtText}</td>
                    <td>${t.customerName}</td>
                    <td class="mono" style="font-size:12px">${t.accountNo}</td>
                    <td>${t.typeText}</td>
                    <td class="text-right ${t.inflow ? 'text-green' : 'text-red'}">
                        ${t.inflow ? '+' : '-'}<fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty recentTxns}">
                <tr><td colspan="5" class="text-muted" style="text-align:center;padding:26px">暂无交易</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>

    <div>
        <div class="card">
            <div class="card-head"><h3>柜台存取款</h3></div>
            <div class="form-item mb-16">
                <label>账号</label>
                <input id="counterAccountNo" type="text" placeholder="请输入客户账号，如 6222020000000001">
            </div>
            <div class="form-item mb-16">
                <label>金额（元）</label>
                <input id="counterAmount" type="number" step="0.01" min="0.01" placeholder="请输入金额">
            </div>
            <div style="display:flex;gap:10px">
                <button class="btn btn-primary" onclick="Bank.counterDeposit()">柜台存款</button>
                <button class="btn btn-outline" onclick="Bank.counterWithdraw()">柜台取款</button>
            </div>
            <p class="form-tip" style="margin-top:10px">柜台业务不受客户登录状态限制，但仍受单笔限额与账户状态约束。</p>
        </div>

        <div class="card flush">
            <div class="card-head" style="padding:16px 20px 0">
                <h3>待审批贷款</h3>
                <a class="btn btn-outline btn-sm" href="${ctx}/admin/loan/list?status=0">全部</a>
            </div>
            <table class="data-table">
                <thead>
                <tr><th>贷款编号</th><th>客户</th><th style="width:110px" class="text-right">金额</th></tr>
                </thead>
                <tbody>
                <c:forEach items="${pendingLoans}" var="l">
                    <tr>
                        <td class="mono" style="font-size:12px">${l.loanNo}</td>
                        <td>${l.customerName}</td>
                        <td class="text-right"><fmt:formatNumber value="${l.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty pendingLoans}">
                    <tr><td colspan="3" class="text-muted" style="text-align:center;padding:26px">暂无待审批贷款</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jsp" %>
