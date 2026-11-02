package com.equipmentborrow.servlet;

import com.equipmentborrow.entity.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 登录过滤器：
 * 对 /student/* 和 /admin/* 路径进行拦截，未登录则跳转登录页。
 */
@WebFilter({"/student/*", "/admin/*"})
public class LoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        User loginUser = (session == null) ? null : (User) session.getAttribute("loginUser");

        if (loginUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 角色校验：管理员路径只能管理员访问
        String uri = req.getRequestURI();
        if (uri.contains("/admin/") && !loginUser.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/student/equipment");
            return;
        }
        // 学生路径只能学生访问
        if (uri.contains("/student/") && loginUser.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin/equipment");
            return;
        }

        chain.doFilter(request, response);
    }
}
