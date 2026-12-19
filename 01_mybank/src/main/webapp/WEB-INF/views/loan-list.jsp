<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="loan"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>贷款服务 - 东部银行个人网银</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/shop-header.jsp" %>

<div class="wrap">
    <c:if test="${not empty msg}">
        <div class="alert ${msgType == 'error' ? 'alert-error' : 'alert-success'}">${msg}</div>
    </c:if>

    <div class="section-title" style="margin-top:0">
        <h2>我的贷款</h2>
        <a class="btn btn-primary btn-sm" href="${ctx}/loan/apply">+ 申请贷款</a>
    </div>

    <div class="loan-list">
        <c:forEach items="${loans}" var="l">
            <div class="loan-card">
                <div class="top">
                    <span class="no">${l.loanNo}</span>
                    <span class="badge ${l.status == 0 ? 'badge-orange badge-gold' : (l.status == 1 ? 'badge-blue' : (l.status == 2 ? 'badge-red' : 'badge-green'))}">${l.statusText}</span>
                    <span class="text-muted" style="font-size:13px">申请时间 ${l.applyTimeText}</span>
                    <span class="spacer"></span>
                    <span class="text-muted" style="font-size:13px">放款账户 <b class="mono">${l.accountNo}</b></span>
                </div>

                <div class="metrics">
                    <div class="metric">
                        <div class="k">贷款本金（元）</div>
                        <div class="v"><fmt:formatNumber value="${l.amount}" minFractionDigits="2" maxFractionDigits="2"/></div>
                    </div>
                    <div class="metric">
                        <div class="k">年化利率 / 期限</div>
                        <div class="v">${l.rate}% · ${l.termMonths} 个月</div>
                    </div>
                    <div class="metric">
                        <div class="k">应还总额（元）</div>
                        <div class="v"><fmt:formatNumber value="${l.totalRepay}" minFractionDigits="2" maxFractionDigits="2"/></div>
                    </div>
                    <div class="metric">
                        <div class="k">剩余应还（元）</div>
                        <div class="v text-red"><fmt:formatNumber value="${l.remaining}" minFractionDigits="2" maxFractionDigits="2"/></div>
                    </div>
                </div>

                <div class="progress">
                    <i style="width:${l.totalRepay > 0 ? (l.repayAmount * 100 / l.totalRepay) : 0}%"></i>
                </div>
                <p class="form-tip" style="margin:4px 0 12px">
                    用途：${l.purpose}
                    <c:if test="${not empty l.approver}"> · 审批人：${l.approver}（${l.approveTimeText}）</c:if>
                    <c:if test="${not empty l.remark}"> · 审批意见：${l.remark}</c:if>
                    · 已还 <fmt:formatNumber value="${l.repayAmount}" minFractionDigits="2" maxFractionDigits="2"/> 元
                </p>

                <c:if test="${l.status == 1}">
                    <div class="ops">
                        <input id="repay-${l.id}" type="number" step="0.01" min="0.01" placeholder="还款金额（元）">
                        <button class="btn btn-primary btn-sm" onclick="Bank.repay(${l.id})">立即还款</button>
                        <span class="form-tip">还款将从放款账户 ${l.accountNo} 扣款</span>
                    </div>
                </c:if>
            </div>
        </c:forEach>

        <c:if test="${empty loans}">
            <div class="card" style="text-align:center;padding:40px">
                <p class="text-muted">您还没有贷款记录，可在线提交贷款申请，审批通过后自动放款到指定账户。</p>
                <a class="btn btn-primary" href="${ctx}/loan/apply">立即申请</a>
            </div>
        </c:if>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/shop-footer.jsp" %>
