package com.equipmentborrow.servlet;

import com.equipmentborrow.dao.BorrowDAO;
import com.equipmentborrow.entity.Borrow;
import com.equipmentborrow.entity.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * 学生 - 查看自己的借用记录。
 */
@WebServlet("/student/record")
public class StudentRecordServlet extends HttpServlet {

    private final BorrowDAO borrowDAO = new BorrowDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("loginUser");

        // 先将已过预计归还时间的记录标记为逾期
        borrowDAO.markOverdue();

        List<Borrow> list = borrowDAO.findByUserId(user.getId());
        req.setAttribute("borrowList", list);
        req.getRequestDispatcher("/student/record.jsp").forward(req, resp);
    }
}
