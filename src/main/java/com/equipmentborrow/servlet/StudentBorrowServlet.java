package com.equipmentborrow.servlet;

import com.equipmentborrow.dao.BorrowDAO;
import com.equipmentborrow.dao.EquipmentDAO;
import com.equipmentborrow.entity.Borrow;
import com.equipmentborrow.entity.Equipment;
import com.equipmentborrow.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 学生 - 提交借用申请。
 */
@WebServlet("/student/borrow")
public class StudentBorrowServlet extends HttpServlet {

    private final BorrowDAO borrowDAO = new BorrowDAO();
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/student/equipment");
            return;
        }
        Equipment eq = equipmentDAO.findById(Integer.parseInt(idStr));
        req.setAttribute("equipment", eq);
        req.getRequestDispatcher("/student/borrowForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String equipmentIdStr = req.getParameter("equipmentId");
        String expectedReturnTimeStr = req.getParameter("expectedReturnTime");

        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("loginUser");

        if (equipmentIdStr == null || expectedReturnTimeStr == null || expectedReturnTimeStr.isEmpty()) {
            req.setAttribute("error", "请填写完整信息");
            doGet(req, resp);
            return;
        }

        Equipment eq = equipmentDAO.findById(Integer.parseInt(equipmentIdStr));
        if (eq == null || !"AVAILABLE".equals(eq.getStatus())) {
            req.setAttribute("error", "该设备当前不可借用");
            doGet(req, resp);
            return;
        }

        // 解析预计归还时间（表单 datetime-local 格式：yyyy-MM-dd'T'HH:mm）
        LocalDateTime expectedReturnTime;
        try {
            expectedReturnTime = LocalDateTime.parse(expectedReturnTimeStr,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        } catch (Exception e) {
            req.setAttribute("error", "预计归还时间格式错误");
            doGet(req, resp);
            return;
        }

        if (!expectedReturnTime.isAfter(LocalDateTime.now())) {
            req.setAttribute("error", "预计归还时间必须晚于当前时间");
            doGet(req, resp);
            return;
        }

        Borrow borrow = new Borrow();
        borrow.setUserId(user.getId());
        borrow.setEquipmentId(eq.getId());
        borrow.setExpectedReturnTime(expectedReturnTime);

        int rows = borrowDAO.insert(borrow);
        if (rows > 0) {
            resp.sendRedirect(req.getContextPath() + "/student/record?msg=申请已提交，等待审核");
        } else {
            req.setAttribute("error", "提交失败，请重试");
            doGet(req, resp);
        }
    }
}
