<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="customer"/>
<c:set var="pageTitle" value="客户管理"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>客户管理 - 东部银行柜台管理</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body class="admin-body">
<%@ include file="/WEB-INF/views/common/admin-header.jsp" %>

<div class="card">
    <div class="card-head">
        <h3>客户列表（共 ${page.total} 户）</h3>
    </div>

    <form class="filter-bar" action="${ctx}/admin/customer/list" method="get">
        <input type="text" name="keyword" value="${keyword}" placeholder="登录名 / 姓名 / 手机号 / 身份证" style="min-width:240px">
        <select name="status">
            <option value="">全部状态</option>
            <option value="1" ${status == 1 ? 'selected' : ''}>正常</option>
            <option value="0" ${status == 0 ? 'selected' : ''}>已冻结</option>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">查询</button>
        <a class="btn btn-outline btn-sm" href="${ctx}/admin/customer/list">重置</a>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th style="width:60px">ID</th>
            <th>登录名</th>
            <th>姓名</th>
            <th style="width:170px">身份证号</th>
            <th style="width:120px">手机号</th>
            <th style="width:90px">账户数</th>
            <th style="width:130px" class="text-right">总余额（元）</th>
            <th style="width:80px">状态</th>
            <th style="width:150px">注册时间</th>
            <th style="width:110px">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="c">
            <tr>
                <td>${c.id}</td>
                <td class="mono">${c.username}</td>
                <td>${c.realName}</td>
                <td class="mono text-muted">${c.idCardMask}</td>
                <td>${c.phone}</td>
                <td>${c.accountCount}</td>
                <td class="text-right"><fmt:formatNumber value="${c.totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></td>
                <td><span class="badge ${c.status == 1 ? 'badge-green' : 'badge-red'}">${c.statusText}</span></td>
                <td class="text-muted">${c.createdAtText}</td>
                <td>
                    <c:choose>
                        <c:when test="${c.status == 1}">
                            <button class="btn btn-outline btn-sm" onclick="Bank.customerStatus(${c.id}, 0)">冻结</button>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-primary btn-sm" onclick="Bank.customerStatus(${c.id}, 1)">解冻</button>
                        </c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="10" class="text-muted" style="text-align:center;padding:30px">没有符合条件的客户</td></tr>
        </c:if>
        </tbody>
    </table>

    <c:if test="${page.pages > 1}">
        <div class="pagination">
            <c:choose>
                <c:when test="${page.pageNum > 1}">
                    <a href="${ctx}/admin/customer/list?pageNum=${page.pageNum - 1}&keyword=${keyword}&status=${status}">上一页</a>
                </c:when>
                <c:otherwise><span class="disabled">上一页</span></c:otherwise>
            </c:choose>
            <c:forEach begin="1" end="${page.pages}" var="i">
                <c:choose>
                    <c:when test="${i == page.pageNum}"><span class="current">${i}</span></c:when>
                    <c:otherwise><a href="${ctx}/admin/customer/list?pageNum=${i}&keyword=${keyword}&status=${status}">${i}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <c:choose>
                <c:when test="${page.pageNum < page.pages}">
                    <a href="${ctx}/admin/customer/list?pageNum=${page.pageNum + 1}&keyword=${keyword}&status=${status}">下一页</a>
                </c:when>
                <c:otherwise><span class="disabled">下一页</span></c:otherwise>
            </c:choose>
        </div>
    </c:if>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jsp" %>
