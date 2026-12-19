<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="txn"/>
<c:set var="pageTitle" value="交易流水"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>交易流水 - 东部银行柜台管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="admin-body">
<%@ include file="/WEB-INF/views/common/admin-header.jsp" %>

<div class="card">
    <div class="card-head">
        <h3>全行交易流水（共 ${page.total} 笔）</h3>
    </div>

    <form class="filter-bar" action="${ctx}/admin/txn/list" method="get">
        <input type="text" name="keyword" value="${keyword}" placeholder="流水号 / 账号 / 备注" style="min-width:220px">
        <select name="txnType">
            <option value="">全部类型</option>
            <option value="OPEN_DEPOSIT" ${txnType == 'OPEN_DEPOSIT' ? 'selected' : ''}>开户存入</option>
            <option value="DEPOSIT" ${txnType == 'DEPOSIT' ? 'selected' : ''}>现金存款</option>
            <option value="WITHDRAW" ${txnType == 'WITHDRAW' ? 'selected' : ''}>现金取款</option>
            <option value="TRANSFER_OUT" ${txnType == 'TRANSFER_OUT' ? 'selected' : ''}>转账转出</option>
            <option value="TRANSFER_IN" ${txnType == 'TRANSFER_IN' ? 'selected' : ''}>转账转入</option>
            <option value="LOAN_DISBURSE" ${txnType == 'LOAN_DISBURSE' ? 'selected' : ''}>贷款放款</option>
            <option value="LOAN_REPAY" ${txnType == 'LOAN_REPAY' ? 'selected' : ''}>贷款还款</option>
        </select>
        <input type="date" name="startDate" value="${startDate}">
        <input type="date" name="endDate" value="${endDate}">
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-outline btn-sm" href="${ctx}/admin/txn/list">重置</a>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th style="width:150px">交易时间</th>
            <th style="width:170px">流水号</th>
            <th style="width:150px">账号</th>
            <th style="width:100px">客户</th>
            <th style="width:100px">类型</th>
            <th style="width:110px" class="text-right">金额（元）</th>
            <th style="width:120px" class="text-right">交易后余额</th>
            <th style="width:70px">渠道</th>
            <th>备注</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="t">
            <tr>
                <td class="text-muted">${t.createdAtText}</td>
                <td class="mono" style="font-size:12px">${t.txnNo}</td>
                <td class="mono">${t.accountNo}</td>
                <td>${t.customerName}</td>
                <td>${t.typeText}</td>
                <td class="text-right ${t.inflow ? 'text-green' : 'text-red'}">
                    ${t.inflow ? '+' : '-'}<fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/>
                </td>
                <td class="text-right"><fmt:formatNumber value="${t.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
                <td>${t.channelText}</td>
                <td class="text-muted">${t.remark}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="9" class="text-muted" style="text-align:center;padding:30px">没有符合条件的流水</td></tr>
        </c:if>
        </tbody>
    </table>

    <c:if test="${page.pages > 1}">
        <div class="pagination">
            <c:choose>
                <c:when test="${page.pageNum > 1}">
                    <a href="${ctx}/admin/txn/list?pageNum=${page.pageNum - 1}&keyword=${keyword}&txnType=${txnType}&startDate=${startDate}&endDate=${endDate}">上一页</a>
                </c:when>
                <c:otherwise><span class="disabled">上一页</span></c:otherwise>
            </c:choose>
            <c:forEach begin="1" end="${page.pages}" var="i">
                <c:choose>
                    <c:when test="${i == page.pageNum}"><span class="current">${i}</span></c:when>
                    <c:otherwise>
                        <a href="${ctx}/admin/txn/list?pageNum=${i}&keyword=${keyword}&txnType=${txnType}&startDate=${startDate}&endDate=${endDate}">${i}</a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>
            <c:choose>
                <c:when test="${page.pageNum < page.pages}">
                    <a href="${ctx}/admin/txn/list?pageNum=${page.pageNum + 1}&keyword=${keyword}&txnType=${txnType}&startDate=${startDate}&endDate=${endDate}">下一页</a>
                </c:when>
                <c:otherwise><span class="disabled">下一页</span></c:otherwise>
            </c:choose>
        </div>
    </c:if>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jsp" %>
