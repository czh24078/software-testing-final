<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="account"/>
<c:set var="pageTitle" value="账户管理"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>账户管理 - 东部银行柜台管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="admin-body">
<%@ include file="/WEB-INF/views/common/admin-header.jsp" %>

<div class="card">
    <div class="card-head">
        <h3>账户列表（共 ${page.total} 户）</h3>
    </div>

    <form class="filter-bar" action="${ctx}/admin/account/list" method="get">
        <input type="text" name="keyword" value="${keyword}" placeholder="账号 / 客户姓名 / 手机号" style="min-width:220px">
        <select name="accountType">
            <option value="">全部类型</option>
            <option value="CHECKING" ${accountType == 'CHECKING' ? 'selected' : ''}>活期一本通</option>
            <option value="SAVINGS" ${accountType == 'SAVINGS' ? 'selected' : ''}>储蓄账户</option>
            <option value="FIXED" ${accountType == 'FIXED' ? 'selected' : ''}>定期存款</option>
        </select>
        <select name="status">
            <option value="">全部状态</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>正常</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>已冻结</option>
            <option value="2" ${status == 2 ? 'selected' : ''}>已销户</option>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-outline btn-sm" href="${ctx}/admin/account/list">重置</a>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th style="width:170px">账号</th>
            <th style="width:140px">客户</th>
            <th style="width:110px">账户类型</th>
            <th style="width:130px" class="text-right">余额（元）</th>
            <th style="width:80px">状态</th>
            <th>开户网点</th>
            <th style="width:140px">开户时间</th>
            <th style="width:110px">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="a">
            <tr>
                <td class="mono">${a.accountNo}</td>
                <td>${a.customerName}<br><span class="text-muted" style="font-size:12px">${a.customerPhone}</span></td>
                <td>${a.typeText}</td>
                <td class="text-right"><b><fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></b></td>
                <td>
                    <span class="badge ${a.status == 1 ? 'badge-green' : (a.status == 0 ? 'badge-red' : 'badge-gray')}">${a.statusText}</span>
                </td>
                <td class="text-muted">${a.branch}</td>
                <td class="text-muted">${a.openTimeText}</td>
                <td>
                    <c:choose>
                        <c:when test="${a.status == 2}">
                            <span class="text-muted" style="font-size:12px">已销户</span>
                        </c:when>
                        <c:when test="${a.status == 1}">
                            <button class="btn btn-outline btn-sm" onclick="Bank.accountStatus(${a.id}, 0)">冻结</button>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-primary btn-sm" onclick="Bank.accountStatus(${a.id}, 1)">解冻</button>
                        </c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="8" class="text-muted" style="text-align:center;padding:30px">没有符合条件的账户</td></tr>
        </c:if>
        </tbody>
    </table>

    <c:if test="${page.pages > 1}">
        <div class="pagination">
            <c:choose>
                <c:when test="${page.pageNum > 1}">
                    <a href="${ctx}/admin/account/list?pageNum=${page.pageNum - 1}&keyword=${keyword}&accountType=${accountType}&status=${status}">上一页</a>
                </c:when>
                <c:otherwise><span class="disabled">上一页</span></c:otherwise>
            </c:choose>
            <c:forEach begin="1" end="${page.pages}" var="i">
                <c:choose>
                    <c:when test="${i == page.pageNum}"><span class="current">${i}</span></c:when>
                    <c:otherwise><a href="${ctx}/admin/account/list?pageNum=${i}&keyword=${keyword}&accountType=${accountType}&status=${status}">${i}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <c:choose>
                <c:when test="${page.pageNum < page.pages}">
                    <a href="${ctx}/admin/account/list?pageNum=${page.pageNum + 1}&keyword=${keyword}&accountType=${accountType}&status=${status}">下一页</a>
                </c:when>
                <c:otherwise><span class="disabled">下一页</span></c:otherwise>
            </c:choose>
        </div>
    </c:if>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jsp" %>
