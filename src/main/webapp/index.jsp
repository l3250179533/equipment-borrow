<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // 首页直接重定向到登录页
    response.sendRedirect(request.getContextPath() + "/login");
%>
