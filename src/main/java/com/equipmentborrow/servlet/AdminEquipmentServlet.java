package com.equipmentborrow.servlet;

import com.equipmentborrow.dao.EquipmentDAO;
import com.equipmentborrow.entity.Equipment;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 管理员 - 设备管理（新增、编辑、删除）。
 * 通过 action 参数区分操作：list(默认)、add、edit、delete、save。
 */
@WebServlet("/admin/equipment")
public class AdminEquipmentServlet extends HttpServlet {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "add":
                req.getRequestDispatcher("/admin/equipmentForm.jsp").forward(req, resp);
                break;
            case "edit": {
                String idStr = req.getParameter("id");
                Equipment eq = equipmentDAO.findById(Integer.parseInt(idStr));
                req.setAttribute("equipment", eq);
                req.getRequestDispatcher("/admin/equipmentForm.jsp").forward(req, resp);
                break;
            }
            case "delete": {
                String idStr = req.getParameter("id");
                equipmentDAO.delete(Integer.parseInt(idStr));
                resp.sendRedirect(req.getContextPath() + "/admin/equipment");
                break;
            }
            default: {
                List<Equipment> list = equipmentDAO.findAll();
                req.setAttribute("equipmentList", list);
                req.getRequestDispatcher("/admin/equipmentList.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String idStr = req.getParameter("id");
        Equipment eq = new Equipment();
        eq.setName(req.getParameter("name"));
        eq.setCode(req.getParameter("code"));
        eq.setType(req.getParameter("type"));
        eq.setStock(Integer.parseInt(req.getParameter("stock")));
        eq.setStatus(req.getParameter("status"));
        eq.setDescription(req.getParameter("description"));

        if (idStr != null && !idStr.isEmpty()) {
            eq.setId(Integer.parseInt(idStr));
            equipmentDAO.update(eq);
        } else {
            equipmentDAO.insert(eq);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/equipment");
    }
}
