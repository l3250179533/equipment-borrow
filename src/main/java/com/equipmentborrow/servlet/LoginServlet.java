package com.equipmentborrow.servlet;

import com.equipmentborrow.dao.UserDAO;
import com.equipmentborrow.entity.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 登录控制器。
 * 验证用户名和密码，成功后将用户对象放入 session 并按角色跳转。
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        User user = userDAO.findByUsername(username);

        if (user == null || !user.getPassword().equals(password)) {
            // 登录失败，记录方便排查（仅记录用户名，不记录密码）
            System.out.println("[Login] 登录失败，用户名：" + username);
            req.setAttribute("error", "用户名或密码错误");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        // 登录成功，将用户信息存入 session
        HttpSession session = req.getSession();
        session.setAttribute("loginUser", user);

        // 按角色跳转
        if (user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin/equipment");
        } else {
            resp.sendRedirect(req.getContextPath() + "/student/equipment");
        }
    }
}
