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
    <title>贷款申请 - 东部银行个人网银</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/shop-header.jsp" %>

<div class="wrap">
    <c:if test="${not empty msg}">
        <div class="alert ${msgType == 'error' ? 'alert-error' : 'alert-success'}">${msg}</div>
    </c:if>

    <div class="section-title" style="margin-top:0">
        <h2>贷款申请</h2>
        <a class="more" href="${ctx}/loan/list">&lsaquo; 返回我的贷款</a>
    </div>

    <div class="detail-grid">
        <div class="panel">
            <div class="panel-title">填写申请信息</div>
            <form action="${ctx}/loan/apply" method="post">
                <div class="form-item mb-16">
                    <label>放款 / 还款账户</label>
                    <select name="accountId" required>
                        <c:forEach items="${accounts}" var="a">
                            <option value="${a.id}" ${a.status != 1 ? 'disabled' : ''}>
                                ${a.accountNo} · ${a.typeText}${a.status != 1 ? '（状态异常）' : ''}
                            </option>
                        </c:forEach>
                    </select>
                    <span class="form-tip">贷款审批通过后本金将直接放款至该账户，后续还款也从该账户扣款</span>
                </div>
                <div class="form-row">
                    <div class="form-item">
                        <label>贷款金额（元）</label>
                        <input type="number" name="amount" step="0.01" min="${loanMin}" max="${loanMax}" placeholder="最低 ${loanMin} 元" required>
                    </div>
                    <div class="form-item">
                        <label>贷款期限</label>
                        <select name="termMonths" required>
                            <option value="3">3 个月（年利率 3.45%）</option>
                            <option value="6">6 个月（年利率 3.65%）</option>
                            <option value="12" selected>12 个月（年利率 3.85%）</option>
                            <option value="24">24 个月（年利率 4.15%）</option>
                            <option value="36">36 个月（年利率 4.35%）</option>
                        </select>
                    </div>
                </div>
                <div class="form-item mb-16">
                    <label>贷款用途</label>
                    <input type="text" name="purpose" maxlength="100" placeholder="如：个人装修消费、资金周转" required>
                </div>
                <button type="submit" class="btn btn-primary btn-lg">提交申请</button>
                <a class="btn btn-outline btn-lg" href="${ctx}/loan/list">取消</a>
            </form>
        </div>

        <div class="panel">
            <div class="panel-title">额度与利率说明</div>
            <table class="data-table">
                <thead>
                <tr><th>期限</th><th>年化利率</th><th>适用场景</th></tr>
                </thead>
                <tbody>
                <tr><td>3 个月</td><td>3.45%</td><td>短期资金周转</td></tr>
                <tr><td>6 个月</td><td>3.65%</td><td>消费分期</td></tr>
                <tr><td>12 个月</td><td>3.85%</td><td>装修、购车</td></tr>
                <tr><td>24 个月</td><td>4.15%</td><td>大额消费</td></tr>
                <tr><td>36 个月</td><td>4.35%</td><td>长期资金需求</td></tr>
                </tbody>
            </table>
            <div class="demo-tip" style="margin-top:16px">
                贷款金额范围：${loanMin} ~ ${loanMax} 元。<br>
                应还总额 = 本金 ×（1 + 年利率 × 期限月数 / 12），还款支持部分还款，还清后自动结清。
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/shop-footer.jsp" %>
