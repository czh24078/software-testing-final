<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="transfer"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>转账汇款 - 东部银行个人网银</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/shop-header.jsp" %>

<div class="wrap">
    <div class="section-title" style="margin-top:0">
        <h2>转账汇款</h2>
        <span class="text-muted" style="font-size:13px">行内实时到账 · 单笔上限 ${limit} 元</span>
    </div>

    <div class="detail-grid">
        <div class="panel">
            <div class="panel-title">填写转账信息</div>
            <form id="transferForm" onsubmit="return Bank.submitTransfer(event)">
                <div class="form-item mb-16">
                    <label>转出账户</label>
                    <select name="fromAccountId" required>
                        <c:forEach items="${accounts}" var="a">
                            <option value="${a.id}" ${a.status != 1 ? 'disabled' : ''}>
                                ${a.accountNo} · ${a.typeText} · 余额 ¥<fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/>${a.status != 1 ? '（不可交易）' : ''}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-item mb-16">
                    <label>转入账号</label>
                    <input type="text" name="toAccountNo" maxlength="32" placeholder="请输入 16 位收款账号" required>
                    <span class="form-tip">演示环境支持向系统内任意正常账户转账，例如 6222020000000003</span>
                </div>
                <div class="form-item mb-16">
                    <label>转账金额（元）</label>
                    <input type="number" name="amount" step="0.01" min="0.01" placeholder="请输入转账金额" required>
                </div>
                <div class="form-item mb-16">
                    <label>附言（选填）</label>
                    <input type="text" name="remark" maxlength="100" placeholder="如：房租、货款">
                </div>
                <button id="transferBtn" type="submit" class="btn btn-primary btn-lg">确认转账</button>
                <a class="btn btn-outline btn-lg" href="${ctx}/account/list">取消</a>
            </form>
        </div>

        <div class="panel">
            <div class="panel-title">转账须知</div>
            <div class="info-grid" style="grid-template-columns:1fr">
                <span>1. 转账成功后，转出与转入账户将各生成一条流水记录，可通过「交易明细」查询。</span>
                <span>2. 单笔转账上限 ${limit} 元，转出账户余额不足时交易将被拒绝。</span>
                <span>3. 转账金额必须大于 0，支持两位小数（分）。</span>
                <span>4. 不能向本账户自身转账；转入账户必须处于正常状态。</span>
                <span>5. 转账过程在数据库事务中完成，任一步失败即整体回滚，不会出现单边扣款。</span>
            </div>
            <div class="demo-tip" style="margin-top:16px">
                演示提示：可先向 <b>lina</b>（李娜）的账户 6222020000000003 转账，再登录 lina 查看转入流水。
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/shop-footer.jsp" %>
