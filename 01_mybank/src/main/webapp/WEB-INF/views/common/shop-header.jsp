<%-- 前台公共头部 --%>
<header class="bank-header">
    <div class="inner">
        <a class="brand-logo" href="${ctx}/index">
           <!-- <span class="mark">东部</span>-->
            <span>东部银行<small>EASTERN  BANK </small></span>
        </a>
        <nav class="nav-links">
            <a href="${ctx}/index" class="${active == 'home' ? 'active' : ''}">我的首页</a>
            <a href="${ctx}/account/list" class="${active == 'account' ? 'active' : ''}">账户管理</a>
            <a href="${ctx}/transfer" class="${active == 'transfer' ? 'active' : ''}">转账汇款</a>
            <a href="${ctx}/txn/list" class="${active == 'txn' ? 'active' : ''}">交易明细</a>
            <a href="${ctx}/loan/list" class="${active == 'loan' ? 'active' : ''}">贷款服务</a>
            <a href="${ctx}/customer/profile" class="${active == 'profile' ? 'active' : ''}">个人中心</a>
            <span class="user-chip">${sessionScope.loginCustomer.realName}</span>
            <a href="${ctx}/logout">退出</a>
        </nav>
    </div>
</header>
