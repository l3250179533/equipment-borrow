<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>我的借用记录 - 学生端</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; background: #f0f2f5; margin: 0; padding: 0; }
        .header { background: #1890ff; color: #fff; padding: 15px 30px; display: flex; justify-content: space-between; align-items: center; }
        .header .user { font-size: 14px; }
        .header a { color: #fff; text-decoration: none; margin-left: 15px; }
        .nav { background: #fff; padding: 10px 30px; border-bottom: 1px solid #eee; }
        .nav a { color: #1890ff; text-decoration: none; margin-right: 20px; font-size: 14px; }
        .nav a.active { font-weight: bold; color: #333; }
        .container { margin: 20px 30px; }
        table { width: 100%; border-collapse: collapse; background: #fff; }
        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #eee; font-size: 14px; }
        th { background: #fafafa; color: #555; }
        .tag { padding: 2px 8px; border-radius: 4px; font-size: 12px; color: #fff; }
        .tag-pending { background: #faad14; }
        .tag-approved { background: #1890ff; }
        .tag-rejected { background: #8c8c8c; }
        .tag-returned { background: #52c41a; }
        .tag-overdue { background: #ff4d4f; }
        .row-overdue { background: #fff1f0; }
        .msg { background: #f6ffed; color: #52c41a; padding: 10px 15px; border: 1px solid #b7eb8f; border-radius: 4px; margin-bottom: 15px; font-size: 14px; }
    </style>
</head>
<body>
<div class="header">
    <span>校园实验室设备借用管理系统 - 学生端</span>
    <span class="user">
        欢迎，<%= ((com.equipmentborrow.entity.User) session.getAttribute("loginUser")).getRealName() %>
        <a href="<%= request.getContextPath() %>/logout">退出登录</a>
    </span>
</div>
<div class="nav">
    <a href="<%= request.getContextPath() %>/student/equipment">设备列表</a>
    <a href="<%= request.getContextPath() %>/student/record" class="active">我的借用记录</a>
</div>
<div class="container">
    <% if (request.getParameter("msg") != null) { %>
        <div class="msg"><%= request.getParameter("msg") %></div>
    <% } %>
    <h3>我的借用记录</h3>
    <table>
        <thead>
        <tr>
            <th>记录ID</th>
            <th>设备名称</th>
            <th>设备编号</th>
            <th>借用时间</th>
            <th>预计归还</th>
            <th>实际归还</th>
            <th>状态</th>
            <th>管理员备注</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${borrowList}" var="b">
            <tr class="${b.status == 'OVERDUE' ? 'row-overdue' : ''}">
                <td>${b.id}</td>
                <td>${b.equipmentName}</td>
                <td>${b.equipmentCode}</td>
                <td>${b.borrowTimeText}</td>
                <td>${b.expectedReturnTimeText}</td>
                <td>${b.actualReturnTimeText}</td>
                <td>
                    <c:choose>
                        <c:when test="${b.status == 'PENDING'}"><span class="tag tag-pending">${b.statusText}</span></c:when>
                        <c:when test="${b.status == 'APPROVED'}"><span class="tag tag-approved">${b.statusText}</span></c:when>
                        <c:when test="${b.status == 'REJECTED'}"><span class="tag tag-rejected">${b.statusText}</span></c:when>
                        <c:when test="${b.status == 'RETURNED'}"><span class="tag tag-returned">${b.statusText}</span></c:when>
                        <c:when test="${b.status == 'OVERDUE'}"><span class="tag tag-overdue">${b.statusText}</span></c:when>
                    </c:choose>
                </td>
                <td>${b.adminRemark}</td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
