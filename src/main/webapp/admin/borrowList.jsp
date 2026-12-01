<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>借用管理 - 管理员端</title>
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
        .btn-success { background: #52c41a; }
        .btn-success:hover { background: #73d13d; }
        .btn-danger { background: #ff4d4f; }
        .btn-danger:hover { background: #ff7875; }
        .tag { padding: 2px 8px; border-radius: 4px; font-size: 12px; color: #fff; }
        .tag-pending { background: #faad14; }
        .tag-approved { background: #1890ff; }
        .tag-rejected { background: #8c8c8c; }
        .tag-returned { background: #52c41a; }
        .tag-overdue { background: #ff4d4f; }
        .row-overdue { background: #fff1f0; }
        .overdue-tip { background: #fff1f0; border: 1px solid #ffa39e; color: #cf1322; padding: 10px 15px; border-radius: 4px; margin-bottom: 15px; font-size: 14px; }
    </style>
    <script>
        function confirmAction(url, msg) {
            if (confirm(msg)) {
                window.location.href = url;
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
    <a href="<%= request.getContextPath() %>/admin/equipment">设备管理</a>
    <a href="<%= request.getContextPath() %>/admin/borrow?action=pending" class="${viewType == 'pending' ? 'active' : ''}">借用审核</a>
    <a href="<%= request.getContextPath() %>/admin/borrow" class="${viewType == 'all' ? 'active' : ''}">全部记录</a>
    <a href="<%= request.getContextPath() %>/admin/borrow?action=overdue" class="${viewType == 'overdue' ? 'active' : ''}">逾期记录</a>
</div>
<div class="container">
    <% if ("overdue".equals(request.getAttribute("viewType"))) { %>
        <div class="overdue-tip">⚠ 以下为已逾期未归还的借用记录，请及时联系学生归还设备。</div>
    <% } %>
    <h3>
        <%
            String vt = (String) request.getAttribute("viewType");
            if ("pending".equals(vt)) out.print("待审核借用申请");
            else if ("overdue".equals(vt)) out.print("逾期记录");
            else out.print("全部借用记录");
        %>
    </h3>
    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>学生姓名</th>
            <th>设备名称</th>
            <th>设备编号</th>
            <th>借用时间</th>
            <th>预计归还</th>
            <th>实际归还</th>
            <th>状态</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${borrowList}" var="b">
            <tr class="${b.status == 'OVERDUE' ? 'row-overdue' : ''}">
                <td>${b.id}</td>
                <td>${b.realName}（${b.username}）</td>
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
                <td>
                    <c:choose>
                        <%-- 待审核：可通过/拒绝 --%>
                        <c:when test="${b.status == 'PENDING'}">
                            <a class="btn btn-success" href="javascript:confirmAction('<%= request.getContextPath() %>/admin/borrow?action=approve&id=${b.id}', '确定通过该借用申请？')">通过</a>
                            <a class="btn btn-danger" href="javascript:confirmAction('<%= request.getContextPath() %>/admin/borrow?action=reject&id=${b.id}', '确定拒绝该借用申请？')">拒绝</a>
                        </c:when>
                        <%-- 已通过或逾期：可确认归还 --%>
                        <c:when test="${b.status == 'APPROVED' || b.status == 'OVERDUE'}">
                            <a class="btn btn-success" href="javascript:confirmAction('<%= request.getContextPath() %>/admin/borrow?action=return&id=${b.id}', '确认该设备已归还？')">确认归还</a>
                        </c:when>
                        <c:otherwise>-</c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
