package com.equipmentborrow.dao;

import com.equipmentborrow.entity.Equipment;
import com.equipmentborrow.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 设备数据访问层，负责 equipment 表的增删改查。
 */
public class EquipmentDAO {

    /**
     * 查询所有设备（按创建时间倒序）。
     */
    public List<Equipment> findAll() {
        String sql = "SELECT id, name, code, type, stock, status, description, create_time FROM equipment ORDER BY id DESC";
        List<Equipment> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    /**
     * 统计状态为 AVAILABLE 且库存 > 0 的设备数量（学生首页展示用）。
     */
    public int countAvailable() {
        String sql = "SELECT COUNT(*) FROM equipment WHERE status = 'AVAILABLE' AND stock > 0";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return 0;
    }

    /**
     * 根据状态查询设备。
     */
    public List<Equipment> findByStatus(String status) {
        String sql = "SELECT id, name, code, type, stock, status, description, create_time FROM equipment WHERE status = ? ORDER BY id DESC";
        List<Equipment> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    /**
     * 根据 ID 查询设备。
     */
    public Equipment findById(Integer id) {
        String sql = "SELECT id, name, code, type, stock, status, description, create_time FROM equipment WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return null;
    }

    /**
     * 新增设备。
     */
    public int insert(Equipment eq) {
        String sql = "INSERT INTO equipment (name, code, type, stock, status, description) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, eq.getName());
            ps.setString(2, eq.getCode());
            ps.setString(3, eq.getType());
            ps.setInt(4, eq.getStock());
            ps.setString(5, eq.getStatus());
            ps.setString(6, eq.getDescription());
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
        return 0;
    }

    /**
     * 更新设备。
     */
    public int update(Equipment eq) {
        String sql = "UPDATE equipment SET name=?, code=?, type=?, stock=?, status=?, description=? WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, eq.getName());
            ps.setString(2, eq.getCode());
            ps.setString(3, eq.getType());
            ps.setInt(4, eq.getStock());
            ps.setString(5, eq.getStatus());
            ps.setString(6, eq.getDescription());
            ps.setInt(7, eq.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
        return 0;
    }

    /**
     * 删除设备。
     */
    public int delete(Integer id) {
        String sql = "DELETE FROM equipment WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
        return 0;
    }

    private Equipment mapRow(ResultSet rs) throws SQLException {
        Equipment eq = new Equipment();
        eq.setId(rs.getInt("id"));
        eq.setName(rs.getString("name"));
        eq.setCode(rs.getString("code"));
        eq.setType(rs.getString("type"));
        eq.setStock(rs.getInt("stock"));
        eq.setStatus(rs.getString("status"));
        eq.setDescription(rs.getString("description"));
        Timestamp ts = rs.getTimestamp("create_time");
        if (ts != null) {
            eq.setCreateTime(ts.toLocalDateTime());
        }
        return eq;
    }
}
