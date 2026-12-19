<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="home"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>我的首页 - 东部银行个人网银</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/shop-header.jsp" %>

<div class="wrap">
    <div class="hero-balance">
        <div>
            <div class="label">我的总资产（元）</div>
            <div class="amount"><small>¥</small><fmt:formatNumber value="${totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></div>
            <div class="meta">户主：${sessionScope.loginCustomer.realName} · 证件号：${sessionScope.loginCustomer.idCardMask}</div>
        </div>
        <div class="hero-side">
            <div class="item">
                <div class="num">${fn:length(accounts)}</div>
                <div class="txt">名下账户</div>
            </div>
            <div class="item">
                <div class="num">${repayingLoanCount}</div>
                <div class="txt">还款中贷款</div>
            </div>
            <div class="item">
                <div class="num"><fmt:formatNumber value="${loanDebt}" minFractionDigits="2" maxFractionDigits="2"/></div>
                <div class="txt">待还金额（元）</div>
            </div>
        </div>
    </div>

    <div class="quick-actions">
        <a class="quick-action" href="${ctx}/account/open">
            <span class="ico">开</span>
            <span><span class="t">在线开户</span><br><span class="d">开立活期 / 储蓄账户</span></span>
        </a>
        <a class="quick-action" href="${ctx}/transfer">
            <span class="ico">转</span>
            <span><span class="t">转账汇款</span><br><span class="d">行内实时到账</span></span>
        </a>
        <a class="quick-action" href="${ctx}/txn/list">
            <span class="ico">查</span>
            <span><span class="t">交易明细</span><br><span class="d">按账户与类型筛选</span></span>
        </a>
        <a class="quick-action" href="${ctx}/loan/list">
            <span class="ico">贷</span>
            <span><span class="t">贷款服务</span><br><span class="d">在线申请与还款</span></span>
        </a>
    </div>

    <div class="section-title">
        <h2>我的账户</h2>
        <a class="more" href="${ctx}/account/list">查看全部 &rsaquo;</a>
    </div>

    <c:choose>
        <c:when test="${empty accounts}">
            <div class="card" style="text-align:center;padding:40px">
                <p class="text-muted">您还没有银行账户，立即在线开立第一个账户吧。</p>
                <a class="btn btn-primary" href="${ctx}/account/open">立即开户</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="account-grid">
                <c:forEach items="${accounts}" var="a">
                    <div class="account-card ${a.accountType == 'SAVINGS' ? 'savings' : (a.accountType == 'FIXED' ? 'fixed' : '')} ${a.status != 1 ? 'frozen' : ''}">
                        <div class="type">${a.typeText}</div>
                        <div class="no">${a.accountNo}</div>
                        <div class="balance"><small>¥</small><fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></div>
                        <div class="foot">
                            <span>${a.statusText} · 开户于 ${a.openTimeText}</span>
                            <span class="ops">
                                <a href="${ctx}/account/detail?id=${a.id}">明细</a>
                            </span>
                        </div>
                        <div class="watermark">云海</div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <div class="section-title">
        <h2>最近交易</h2>
        <a class="more" href="${ctx}/txn/list">全部流水 &rsaquo;</a>
    </div>

    <div class="card flush">
        <div class="card-head"><h3>最近 6 笔交易</h3></div>
        <table class="txn-table">
            <thead>
            <tr>
                <th style="width:180px">交易时间</th>
                <th>交易类型</th>
                <th>账号</th>
                <th>对方账号</th>
                <th style="width:130px" class="text-right">金额（元）</th>
                <th style="width:130px" class="text-right">交易后余额</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${recentTxns}" var="t">
                <tr>
                    <td class="text-muted">${t.createdAtText}</td>
                    <td>${t.typeText}<span class="badge badge-gray" style="margin-left:6px">${t.channelText}</span></td>
                    <td class="mono">${t.accountNo}</td>
                    <td class="mono text-muted">${empty t.oppositeAccountNo ? '—' : t.oppositeAccountNo}</td>
                    <td class="text-right ${t.inflow ? 'amount-in' : 'amount-out'}">
                        ${t.inflow ? '+' : '-'}<fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/>
                    </td>
                    <td class="text-right"><fmt:formatNumber value="${t.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty recentTxns}">
                <tr><td colspan="6" class="text-muted" style="text-align:center;padding:30px">暂无交易记录</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/shop-footer.jsp" %>
