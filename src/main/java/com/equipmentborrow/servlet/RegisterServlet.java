package com.equipmentborrow.servlet;

import com.equipmentborrow.dao.UserDAO;
import com.equipmentborrow.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 注册控制器：学生自行注册账号。
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String realName = req.getParameter("realName");

        // 简单校验
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || realName == null || realName.trim().isEmpty()) {
            req.setAttribute("error", "所有字段均为必填项");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        // 检查用户名是否已存在
        if (userDAO.findByUsername(username) != null) {
            req.setAttribute("error", "用户名已存在");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(realName);
        user.setRole("student"); // 注册默认学生角色

        int rows = userDAO.insert(user);
        if (rows > 0) {
            req.setAttribute("success", "注册成功，请登录");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        } else {
            req.setAttribute("error", "注册失败，请重试");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
        }
    }
}
