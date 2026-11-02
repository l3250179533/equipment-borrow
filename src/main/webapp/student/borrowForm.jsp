<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>申请借用 - 学生端</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; background: #f0f2f5; margin: 0; padding: 0; }
        .header { background: #1890ff; color: #fff; padding: 15px 30px; display: flex; justify-content: space-between; align-items: center; }
        .header .user { font-size: 14px; }
        .header a { color: #fff; text-decoration: none; margin-left: 15px; }
        .nav { background: #fff; padding: 10px 30px; border-bottom: 1px solid #eee; }
        .nav a { color: #1890ff; text-decoration: none; margin-right: 20px; font-size: 14px; }
        .nav a.active { font-weight: bold; color: #333; }
        .container { margin: 20px 30px; }
        .card { background: #fff; padding: 25px; border-radius: 6px; max-width: 500px; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; color: #555; font-size: 14px; }
        input[type="datetime-local"], input[type="text"] { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; font-size: 14px; }
        button { padding: 10px 25px; background: #1890ff; color: #fff; border: none; border-radius: 4px; font-size: 15px; cursor: pointer; }
        button:hover { background: #40a9ff; }
        .info { background: #e6f7ff; padding: 12px; border-radius: 4px; margin-bottom: 20px; font-size: 14px; color: #1890ff; }
        .error { color: #ff4d4f; font-size: 13px; margin-bottom: 10px; }
        .btn-back { display: inline-block; padding: 8px 16px; background: #fff; color: #666; border: 1px solid #ddd; border-radius: 4px; text-decoration: none; font-size: 14px; margin-left: 10px; }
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
    <a href="<%= request.getContextPath() %>/student/record">我的借用记录</a>
</div>
<div class="container">
    <div class="card">
        <h3>申请借用</h3>
        <% if (request.getAttribute("error") != null) { %>
            <div class="error"><%= request.getAttribute("error") %></div>
        <% } %>
        <%
            com.equipmentborrow.entity.Equipment eq = (com.equipmentborrow.entity.Equipment) request.getAttribute("equipment");
        %>
        <div class="info">
            <strong>设备：</strong><%= eq.getName() %>（编号：<%= eq.getCode() %>）<br>
            <strong>类型：</strong><%= eq.getType() %> &nbsp;
            <strong>当前库存：</strong><%= eq.getStock() %>
        </div>
        <form action="<%= request.getContextPath() %>/student/borrow" method="post">
            <input type="hidden" name="equipmentId" value="<%= eq.getId() %>">
            <div class="form-group">
                <label>预计归还时间 *</label>
                <input type="datetime-local" name="expectedReturnTime" required>
            </div>
            <button type="submit">提交申请</button>
            <a class="btn-back" href="<%= request.getContextPath() %>/student/equipment">取消</a>
        </form>
    </div>
</div>
</body>
</html>
