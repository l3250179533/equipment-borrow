<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>设备管理 - 管理员端</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; background: #f0f2f5; margin: 0; padding: 0; }
        .header { background: #722ed1; color: #fff; padding: 15px 30px; display: flex; justify-content: space-between; align-items: center; }
        .header .user { font-size: 14px; }
        .header a { color: #fff; text-decoration: none; margin-left: 15px; }
        .nav { background: #fff; padding: 10px 30px; border-bottom: 1px solid #eee; }
        .nav a { color: #722ed1; text-decoration: none; margin-right: 20px; font-size: 14px; }
        .nav a.active { font-weight: bold; color: #333; }
        .container { margin: 20px 30px; }
        table { width: 100%; border-collapse: collapse; background: #fff; }
        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #eee; font-size: 14px; }
        th { background: #fafafa; color: #555; }
        .btn { display: inline-block; padding: 5px 12px; background: #722ed1; color: #fff; text-decoration: none; border-radius: 4px; font-size: 13px; margin-right: 5px; }
        .btn:hover { background: #9254de; }
        .btn-danger { background: #ff4d4f; }
        .btn-danger:hover { background: #ff7875; }
        .btn-success { background: #52c41a; }
        .btn-success:hover { background: #73d13d; }
        .tag { padding: 2px 8px; border-radius: 4px; font-size: 12px; color: #fff; }
        .tag-available { background: #52c41a; }
        .tag-borrowed { background: #faad14; }
        .tag-repair { background: #ff4d4f; }
        .toolbar { margin-bottom: 15px; }
    </style>
    <script>
        function confirmDelete(id) {
            if (confirm("确定要删除该设备吗？")) {
                window.location.href = "<%= request.getContextPath() %>/admin/equipment?action=delete&id=" + id;
            }
        }
    </script>
</head>
<body>
<div class="header">
    <span>校园实验室设备借用管理系统 - 管理员端</span>
    <span class="user">
        欢迎，<%= ((com.equipmentborrow.entity.User) session.getAttribute("loginUser")).getRealName() %>
        <a href="<%= request.getContextPath() %>/logout">退出登录</a>
    </span>
</div>
<div class="nav">
    <a href="<%= request.getContextPath() %>/admin/equipment" class="active">设备管理</a>
    <a href="<%= request.getContextPath() %>/admin/borrow?action=pending">借用审核</a>
    <a href="<%= request.getContextPath() %>/admin/borrow">全部记录</a>
    <a href="<%= request.getContextPath() %>/admin/borrow?action=overdue">逾期记录</a>
</div>
<div class="container">
    <div class="toolbar">
        <a class="btn btn-success" href="<%= request.getContextPath() %>/admin/equipment?action=add">+ 新增设备</a>
    </div>
    <h3>设备列表</h3>
    <table>
        <thead>
        <tr>
            <th>ID</th>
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
                <td>${equipment.id}</td>
                <td>${equipment.code}</td>
                <td>${equipment.name}</td>
                <td>${equipment.type}</td>
                <td>${equipment.stock}</td>
                <td>
                    <c:choose>
                        <c:when test="${equipment.status == 'AVAILABLE'}"><span class="tag tag-available">${equipment.statusText}</span></c:when>
                        <c:when test="${equipment.status == 'BORROWED'}"><span class="tag tag-borrowed">${equipment.statusText}</span></c:when>
                        <c:otherwise><span class="tag tag-repair">${equipment.statusText}</span></c:otherwise>
                    </c:choose>
                </td>
                <td>${equipment.description}</td>
                <td>
                    <a class="btn" href="<%= request.getContextPath() %>/admin/equipment?action=edit&id=${equipment.id}">编辑</a>
                    <a class="btn btn-danger" href="javascript:confirmDelete(${equipment.id})">删除</a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
