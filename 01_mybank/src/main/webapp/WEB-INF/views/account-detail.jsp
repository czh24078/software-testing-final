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
    <title>账户明细 - 东部银行个人网银</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/shop-header.jsp" %>

<div class="wrap">
    <div class="section-title" style="margin-top:0">
        <h2>账户明细</h2>
        <a class="more" href="${ctx}/account/list">&lsaquo; 返回账户列表</a>
    </div>

    <c:if test="${account.status != 1}">
        <div class="frozen-banner">该账户当前状态为「${account.statusText}」，无法办理收付业务，如有疑问请联系开户网点。</div>
    </c:if>

    <div class="detail-grid">
        <div class="panel">
            <div class="panel-title">账户信息</div>
            <div class="info-grid">
                <span>账号</span><b class="mono">${account.accountNo}</b>
                <span>账户类型</span><b>${account.typeText}</b>
                <span>账户状态</span>
                <b>
                    <span class="badge ${account.status == 1 ? 'badge-green' : (account.status == 0 ? 'badge-red' : 'badge-gray')}">${account.statusText}</span>
                </b>
                <span>账户余额</span><b style="color:var(--primary);font-size:16px">¥ <fmt:formatNumber value="${account.balance}" minFractionDigits="2" maxFractionDigits="2"/></b>
                <span>开户网点</span><b>${account.branch}</b>
                <span>开户时间</span><b>${account.openTimeText}</b>
            </div>

            <c:if test="${account.status == 1}">
                <div class="panel-title" style="margin-top:22px">快捷存取</div>
                <div class="form-item">
                    <label>交易金额（元）</label>
                    <input id="quickAmount" type="number" step="0.01" min="0.01" placeholder="请输入金额">
                </div>
                <div class="mt-16" style="display:flex;gap:10px">
                    <button class="btn btn-primary" onclick="Bank.quickDeposit(${account.id})">存入</button>
                    <button class="btn btn-outline" onclick="Bank.quickWithdraw(${account.id})">取出</button>
                </div>
                <p class="form-tip" style="margin-top:10px">单笔取款上限 20,000 元；存款单笔上限 100,000 元。</p>
                <a class="btn btn-gold btn-block mt-16" href="${ctx}/transfer">前往转账汇款</a>
            </c:if>
        </div>

        <div class="card flush">
            <div class="card-head" style="padding:16px 20px 0">
                <h3>交易流水（共 ${page.total} 笔）</h3>
                <div class="tabs" style="margin:0">
                    <a href="${ctx}/account/detail?id=${account.id}" class="${empty txnType ? 'active' : ''}">全部</a>
                    <a href="${ctx}/account/detail?id=${account.id}&txnType=DEPOSIT" class="${txnType == 'DEPOSIT' ? 'active' : ''}">存款</a>
                    <a href="${ctx}/account/detail?id=${account.id}&txnType=WITHDRAW" class="${txnType == 'WITHDRAW' ? 'active' : ''}">取款</a>
                    <a href="${ctx}/account/detail?id=${account.id}&txnType=TRANSFER_OUT" class="${txnType == 'TRANSFER_OUT' ? 'active' : ''}">转出</a>
                    <a href="${ctx}/account/detail?id=${account.id}&txnType=TRANSFER_IN" class="${txnType == 'TRANSFER_IN' ? 'active' : ''}">转入</a>
                </div>
            </div>
            <table class="txn-table">
                <thead>
                <tr>
                    <th style="width:170px">交易时间</th>
                    <th style="width:130px">交易类型</th>
                    <th style="width:150px">对方账号</th>
                    <th style="width:120px" class="text-right">金额（元）</th>
                    <th style="width:120px" class="text-right">交易后余额</th>
                    <th>备注</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${page.list}" var="t">
                    <tr>
                        <td class="text-muted">${t.createdAtText}</td>
                        <td>${t.typeText}</td>
                        <td class="mono text-muted">${empty t.oppositeAccountNo ? '—' : t.oppositeAccountNo}</td>
                        <td class="text-right ${t.inflow ? 'amount-in' : 'amount-out'}">
                            ${t.inflow ? '+' : '-'}<fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/>
                        </td>
                        <td class="text-right"><fmt:formatNumber value="${t.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td class="text-muted">${t.remark}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty page.list}">
                    <tr><td colspan="6" class="text-muted" style="text-align:center;padding:30px">暂无流水记录</td></tr>
                </c:if>
                </tbody>
            </table>

            <c:if test="${page.pages > 1}">
                <div class="pagination" style="margin-bottom:18px">
                    <c:choose>
                        <c:when test="${page.pageNum > 1}">
                            <a href="${ctx}/account/detail?id=${account.id}&pageNum=${page.pageNum - 1}&txnType=${txnType}">上一页</a>
                        </c:when>
                        <c:otherwise><span class="disabled">上一页</span></c:otherwise>
                    </c:choose>
                    <c:forEach begin="1" end="${page.pages}" var="i">
                        <c:choose>
                            <c:when test="${i == page.pageNum}"><span class="current">${i}</span></c:when>
                            <c:otherwise><a href="${ctx}/account/detail?id=${account.id}&pageNum=${i}&txnType=${txnType}">${i}</a></c:otherwise>
                        </c:choose>
                    </c:forEach>
                    <c:choose>
                        <c:when test="${page.pageNum < page.pages}">
                            <a href="${ctx}/account/detail?id=${account.id}&pageNum=${page.pageNum + 1}&txnType=${txnType}">下一页</a>
                        </c:when>
                        <c:otherwise><span class="disabled">下一页</span></c:otherwise>
                    </c:choose>
                </div>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/shop-footer.jsp" %>
