<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="校园实验室设备借用管理系统 - 登录">
    <title>登录 - 校园实验室设备借用管理系统</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; background: #f0f2f5; margin: 0; padding: 0; }
        .container { width: 360px; margin: 100px auto; background: #fff; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
        h2 { text-align: center; color: #333; margin-bottom: 25px; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; color: #555; font-size: 14px; }
        input[type="text"], input[type="password"] { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; font-size: 14px; }
        button { width: 100%; padding: 10px; background: #1890ff; color: #fff; border: none; border-radius: 4px; font-size: 15px; cursor: pointer; }
        button:hover { background: #40a9ff; }
        .error { color: #ff4d4f; font-size: 13px; margin-bottom: 10px; text-align: center; }
        .success { color: #52c41a; font-size: 13px; margin-bottom: 10px; text-align: center; }
        .link { text-align: center; margin-top: 15px; font-size: 13px; }
        .link a { color: #1890ff; text-decoration: none; }
        .tip { color: #999; font-size: 12px; text-align: center; margin-top: 15px; }
    </style>
</head>
<body>
<div class="container">
    <h2>设备借用管理系统</h2>
    <% if (request.getAttribute("error") != null) { %>
        <div class="error"><%= request.getAttribute("error") %></div>
    <% } %>
    <% if (request.getAttribute("success") != null) { %>
        <div class="success"><%= request.getAttribute("success") %></div>
    <% } %>
    <form action="<%= request.getContextPath() %>/login" method="post">
        <div class="form-group">
            <label>用户名</label>
            <input type="text" name="username" required>
        </div>
        <div class="form-group">
            <label>密码</label>
            <input type="password" name="password" required>
        </div>
        <button type="submit">登 录</button>
    </form>
    <div class="link">
        还没有账号？<a href="<%= request.getContextPath() %>/register">立即注册</a>
    </div>
    <div class="tip">
        测试账号：admin/123456（管理员） &nbsp; student/123456（学生）
    </div>
</div>
</body>
</html>
