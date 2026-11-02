package com.equipmentborrow.servlet;

import com.equipmentborrow.dao.BorrowDAO;
import com.equipmentborrow.dao.EquipmentDAO;
import com.equipmentborrow.entity.Borrow;
import com.equipmentborrow.entity.Equipment;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 管理员 - 借用管理（审核申请、确认归还、查看逾期记录）。
 * action: list(全部)、pending(待审核)、overdue(逾期)、approve、reject、return。
 */
@WebServlet("/admin/borrow")
public class AdminBorrowServlet extends HttpServlet {

    private final BorrowDAO borrowDAO = new BorrowDAO();
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        // 先将已过预计归还时间的记录标记为逾期
        borrowDAO.markOverdue();

        switch (action) {
            case "pending": {
                List<Borrow> list = borrowDAO.findByStatus("PENDING");
                req.setAttribute("borrowList", list);
                req.setAttribute("viewType", "pending");
                break;
            }
            case "overdue": {
                List<Borrow> list = borrowDAO.findByStatus("OVERDUE");
                req.setAttribute("borrowList", list);
                req.setAttribute("viewType", "overdue");
                break;
            }
            case "approve": {
                String idStr = req.getParameter("id");
                Integer id = Integer.parseInt(idStr);
                Borrow borrow = borrowDAO.findById(id);
                if (borrow != null && "PENDING".equals(borrow.getStatus())) {
                    borrowDAO.updateStatus(id, "APPROVED", "审核通过");
                    // 借用后若库存为0则设备状态改为已借出
                    Equipment eq = equipmentDAO.findById(borrow.getEquipmentId());
                    if (eq != null) {
                        int newStock = eq.getStock() - 1;
                        eq.setStock(Math.max(0, newStock));
                        if (newStock <= 0) {
                            eq.setStatus("BORROWED");
                        }
                        equipmentDAO.update(eq);
                    }
                }
                resp.sendRedirect(req.getContextPath() + "/admin/borrow?action=pending");
                return;
            }
            case "reject": {
                String idStr = req.getParameter("id");
                Integer id = Integer.parseInt(idStr);
                borrowDAO.updateStatus(id, "REJECTED", "审核未通过");
                resp.sendRedirect(req.getContextPath() + "/admin/borrow?action=pending");
                return;
            }
            case "return": {
                String idStr = req.getParameter("id");
                Integer id = Integer.parseInt(idStr);
                Borrow borrow = borrowDAO.findById(id);
                if (borrow != null) {
                    borrowDAO.confirmReturn(id);
                    // 归还后库存+1，若设备状态为已借出则改回可借用
                    Equipment eq = equipmentDAO.findById(borrow.getEquipmentId());
                    if (eq != null) {
                        eq.setStock(eq.getStock() + 1);
                        if ("BORROWED".equals(eq.getStatus())) {
                            eq.setStatus("AVAILABLE");
                        }
                        equipmentDAO.update(eq);
                    }
                }
                resp.sendRedirect(req.getContextPath() + "/admin/borrow");
                return;
            }
            default: {
                List<Borrow> list = borrowDAO.findAll();
                req.setAttribute("borrowList", list);
                req.setAttribute("viewType", "all");
            }
        }

        req.getRequestDispatcher("/admin/borrowList.jsp").forward(req, resp);
    }
}
