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
 * 学生 - 查看可借用设备列表。
 */
@WebServlet("/student/equipment")
public class StudentEquipmentServlet extends HttpServlet {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 查询所有设备，学生可看到全部状态（便于了解哪些可借）
        List<Equipment> list = equipmentDAO.findAll();
        req.setAttribute("equipmentList", list);
        req.getRequestDispatcher("/student/equipment.jsp").forward(req, resp);
    }
}
