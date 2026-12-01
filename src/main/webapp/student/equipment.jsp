<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>可借用设备 - 学生端</title>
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
        .btn { display: inline-block; padding: 5px 12px; background: #1890ff; color: #fff; text-decoration: none; border-radius: 4px; font-size: 13px; }
        .btn:hover { background: #40a9ff; }
        .btn-disabled { background: #ccc; cursor: not-allowed; }
        .tag { padding: 2px 8px; border-radius: 4px; font-size: 12px; color: #fff; }
        .tag-available { background: #52c41a; }
        .tag-borrowed { background: #faad14; }
        .tag-repair { background: #ff4d4f; }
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
    <a href="<%= request.getContextPath() %>/student/equipment" class="active">设备列表</a>
    <a href="<%= request.getContextPath() %>/student/record">我的借用记录</a>
</div>
<div class="container">
    <h3>可借用设备</h3>
    <table>
        <thead>
        <tr>
            <th>设备编号</th>
            <th>设备名称</th>
            <th>类型</th>
            <th>库存</th>
            <th>状态</th>
            <th>描述</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${equipmentList}" var="equipment">
            <tr>
                <td>${equipment.code}</td>
                <td>${equipment.name}</td>
                <td>${equipment.type}</td>
                <td>${equipment.stock}</td>
                <td>
                    <c:choose>
                        <c:when test="${equipment.status == 'AVAILABLE'}">
                            <span class="tag tag-available">${equipment.statusText}</span>
                        </c:when>
                        <c:when test="${equipment.status == 'BORROWED'}">
                            <span class="tag tag-borrowed">${equipment.statusText}</span>
                        </c:when>
                        <c:otherwise>
                            <span class="tag tag-repair">${equipment.statusText}</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>${equipment.description}</td>
                <td>
                    <c:choose>
                        <c:when test="${equipment.status == 'AVAILABLE' && equipment.stock > 0}">
                            <a class="btn" href="<%= request.getContextPath() %>/student/borrow?id=${equipment.id}">申请借用</a>
                        </c:when>
                        <c:otherwise>
                            <span class="btn btn-disabled">不可借用</span>
                        </c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
