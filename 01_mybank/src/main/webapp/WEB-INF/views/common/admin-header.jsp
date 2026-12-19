<%-- 后台公共侧边栏与顶栏 --%>
<div class="admin-sidebar">
    <div class="brand">
        <span>东部银行</span>
        <small>柜台业务管理系统</small>
    </div>
    <a href="${ctx}/admin/index" class="${active == 'dashboard' ? 'active' : ''}">数据看板</a>
    <div class="group-title">客户与账户</div>
    <a href="${ctx}/admin/customer/list" class="${active == 'customer' ? 'active' : ''}">客户管理</a>
    <a href="${ctx}/admin/account/list" class="${active == 'account' ? 'active' : ''}">账户管理</a>
    <div class="group-title">交易与信贷</div>
    <a href="${ctx}/admin/txn/list" class="${active == 'txn' ? 'active' : ''}">交易流水</a>
    <a href="${ctx}/admin/loan/list" class="${active == 'loan' ? 'active' : ''}">贷款审批</a>
    <div class="group-title">其它</div>
    <a href="${ctx}/index" target="_blank">前台网银</a>
    <a href="${ctx}/admin/logout">退出登录</a>
</div>

<div class="admin-main">
    <div class="admin-topbar">
        <div class="crumb">${pageTitle}</div>
        <div class="right">
            <span>${sessionScope.loginAdmin.realName}（${sessionScope.loginAdmin.roleText}）</span>
            <a href="${ctx}/admin/logout" class="btn btn-outline btn-sm">退出</a>
        </div>
    </div>
    <div class="admin-content">
        <c:if test="${not empty msg}">
            <div class="alert ${msgType == 'error' ? 'alert-error' : 'alert-success'}">${msg}</div>
        </c:if>
