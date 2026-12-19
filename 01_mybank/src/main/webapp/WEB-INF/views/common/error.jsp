<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>操作提示 - 东部银行</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>
<div class="wrap" style="max-width:640px;padding-top:70px">
    <div class="panel" style="text-align:center">
        <div style="font-size:52px;line-height:1">⚠️</div>
        <h2 style="margin:16px 0 8px">${empty message ? '操作未能完成' : message}</h2>
        <p class="text-muted">
            错误码：${empty code ? '500' : code}<br>
            <c:if test="${not empty uri}">请求地址：${uri}</c:if>
        </p>
        <div class="mt-16">
            <a class="btn btn-primary" href="${ctx}/index">返回我的首页</a>
            <a class="btn btn-outline" href="javascript:history.back()">返回上一页</a>
        </div>
    </div>
</div>
</body>
</html>
