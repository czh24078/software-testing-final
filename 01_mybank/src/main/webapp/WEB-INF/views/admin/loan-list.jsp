<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="loan"/>
<c:set var="pageTitle" value="贷款审批"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>贷款审批 - 东部银行柜台管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="admin-body">
<%@ include file="/WEB-INF/views/common/admin-header.jsp" %>

<div class="card">
    <div class="card-head">
        <h3>贷款申请（共 ${page.total} 笔）</h3>
    </div>

    <form class="filter-bar" action="${ctx}/admin/loan/list" method="get">
        <input type="text" name="keyword" value="${keyword}" placeholder="贷款编号 / 客户姓名" style="min-width:220px">
        <select name="status">
            <option value="">全部状态</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>待审批</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>还款中</option>
            <option value="2" ${status == 2 ? 'selected' : ''}>已拒绝</option>
            <option value="3" ${status == 3 ? 'selected' : ''}>已结清</option>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-outline btn-sm" href="${ctx}/admin/loan/list">重置</a>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th style="width:170px">贷款编号</th>
            <th style="width:100px">客户</th>
            <th style="width:150px">放款账户</th>
            <th style="width:110px" class="text-right">本金（元）</th>
            <th style="width:90px">利率 / 期限</th>
            <th style="width:130px" class="text-right">应还总额</th>
            <th style="width:120px" class="text-right">已还金额</th>
            <th style="width:90px">状态</th>
            <th style="width:140px">申请时间</th>
            <th style="width:130px">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="l">
            <tr>
                <td class="mono" style="font-size:12px">${l.loanNo}</td>
                <td>${l.customerName}</td>
                <td class="mono" style="font-size:12px">${l.accountNo}</td>
                <td class="text-right"><fmt:formatNumber value="${l.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
                <td>${l.rate}% / ${l.termMonths}月</td>
                <td class="text-right"><fmt:formatNumber value="${l.totalRepay}" minFractionDigits="2" maxFractionDigits="2"/></td>
                <td class="text-right"><fmt:formatNumber value="${l.repayAmount}" minFractionDigits="2" maxFractionDigits="2"/></td>
                <td>
                    <span class="badge ${l.status == 0 ? 'badge-gold' : (l.status == 1 ? 'badge-blue' : (l.status == 2 ? 'badge-red' : 'badge-green'))}">${l.statusText}</span>
                </td>
                <td class="text-muted">${l.applyTimeText}</td>
                <td>
                    <div class="table-actions">
                        <c:choose>
                            <c:when test="${l.status == 0}">
                                <button class="btn btn-primary btn-sm" onclick="Bank.loanApprove(${l.id})">通过并放款</button>
                                <button class="btn btn-outline btn-sm" onclick="Bank.loanReject(${l.id})">拒绝</button>
                            </c:when>
                            <c:otherwise>
                                <span class="text-muted" style="font-size:12px">
                                    <c:if test="${not empty l.approver}">${l.approver}</c:if>
                                    <c:if test="${not empty l.approveTimeText}"><br>${l.approveTimeText}</c:if>
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="10" class="text-muted" style="text-align:center;padding:30px">没有符合条件的贷款记录</td></tr>
        </c:if>
        </tbody>
    </table>

    <c:if test="${page.pages > 1}">
        <div class="pagination">
            <c:choose>
                <c:when test="${page.pageNum > 1}">
                    <a href="${ctx}/admin/loan/list?pageNum=${page.pageNum - 1}&keyword=${keyword}&status=${status}">上一页</a>
                </c:when>
                <c:otherwise><span class="disabled">上一页</span></c:otherwise>
            </c:choose>
            <c:forEach begin="1" end="${page.pages}" var="i">
                <c:choose>
                    <c:when test="${i == page.pageNum}"><span class="current">${i}</span></c:when>
                    <c:otherwise><a href="${ctx}/admin/loan/list?pageNum=${i}&keyword=${keyword}&status=${status}">${i}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <c:choose>
                <c:when test="${page.pageNum < page.pages}">
                    <a href="${ctx}/admin/loan/list?pageNum=${page.pageNum + 1}&keyword=${keyword}&status=${status}">下一页</a>
                </c:when>
                <c:otherwise><span class="disabled">下一页</span></c:otherwise>
            </c:choose>
        </div>
    </c:if>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jsp" %>
