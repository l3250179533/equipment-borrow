<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><%= request.getAttribute("equipment") == null ? "新增设备" : "编辑设备" %> - 管理员端</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; background: #f0f2f5; margin: 0; padding: 0; }
        .header { background: #722ed1; color: #fff; padding: 15px 30px; display: flex; justify-content: space-between; align-items: center; }
        .header .user { font-size: 14px; }
        .header a { color: #fff; text-decoration: none; margin-left: 15px; }
        .nav { background: #fff; padding: 10px 30px; border-bottom: 1px solid #eee; }
        .nav a { color: #722ed1; text-decoration: none; margin-right: 20px; font-size: 14px; }
        .nav a.active { font-weight: bold; color: #333; }
        .container { margin: 20px 30px; }
        .card { background: #fff; padding: 25px; border-radius: 6px; max-width: 600px; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; color: #555; font-size: 14px; }
        input[type="text"], input[type="number"], select, textarea { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; font-size: 14px; }
        textarea { resize: vertical; min-height: 80px; }
        button { padding: 10px 25px; background: #722ed1; color: #fff; border: none; border-radius: 4px; font-size: 15px; cursor: pointer; }
        button:hover { background: #9254de; }
        .btn-back { display: inline-block; padding: 8px 16px; background: #fff; color: #666; border: 1px solid #ddd; border-radius: 4px; text-decoration: none; font-size: 14px; margin-left: 10px; }
    </style>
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
    <div class="card">
        <%
            com.equipmentborrow.entity.Equipment eq = (com.equipmentborrow.entity.Equipment) request.getAttribute("equipment");
            boolean isEdit = (eq != null);
        %>
        <h3><%= isEdit ? "编辑设备" : "新增设备" %></h3>
        <form action="<%= request.getContextPath() %>/admin/equipment" method="post">
            <% if (isEdit) { %>
                <input type="hidden" name="id" value="<%= eq.getId() %>">
            <% } %>
            <div class="form-group">
                <label>设备编号 *</label>
                <input type="text" name="code" value="<%= isEdit ? eq.getCode() : "" %>" required>
            </div>
            <div class="form-group">
                <label>设备名称 *</label>
                <input type="text" name="name" value="<%= isEdit ? eq.getName() : "" %>" required>
            </div>
            <div class="form-group">
                <label>设备类型 *</label>
                <input type="text" name="type" value="<%= isEdit ? eq.getType() : "" %>" required>
            </div>
            <div class="form-group">
                <label>库存数量 *</label>
                <input type="number" name="stock" min="0" value="<%= isEdit ? eq.getStock() : "1" %>" required>
            </div>
            <div class="form-group">
                <label>状态 *</label>
                <select name="status" required>
                    <option value="AVAILABLE" <%= isEdit && "AVAILABLE".equals(eq.getStatus()) ? "selected" : "" %>>可借用</option>
                    <option value="BORROWED" <%= isEdit && "BORROWED".equals(eq.getStatus()) ? "selected" : "" %>>已借出</option>
                    <option value="REPAIR" <%= isEdit && "REPAIR".equals(eq.getStatus()) ? "selected" : "" %>>维修中</option>
                </select>
            </div>
            <div class="form-group">
                <label>设备描述</label>
                <textarea name="description"><%= isEdit && eq.getDescription() != null ? eq.getDescription() : "" %></textarea>
            </div>
            <button type="submit">保存</button>
            <a class="btn-back" href="<%= request.getContextPath() %>/admin/equipment">取消</a>
        </form>
    </div>
</div>
</body>
</html>
