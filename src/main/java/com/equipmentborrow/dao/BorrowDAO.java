package com.equipmentborrow.dao;

import com.equipmentborrow.entity.Borrow;
import com.equipmentborrow.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 借用记录数据访问层，负责 borrow 表的增删改查。
 */
public class BorrowDAO {

    /**
     * 查询某学生的所有借用记录（含设备名称、学生姓名）。
     */
    public List<Borrow> findByUserId(Integer userId) {
        String sql = "SELECT b.id, b.user_id, b.equipment_id, b.borrow_time, b.expected_return_time, "
                + "b.actual_return_time, b.status, b.admin_remark, b.create_time, "
                + "u.username, u.real_name, e.name AS equipment_name, e.code AS equipment_code "
                + "FROM borrow b "
                + "LEFT JOIN `user` u ON b.user_id = u.id "
                + "LEFT JOIN equipment e ON b.equipment_id = e.id "
                + "WHERE b.user_id = ? ORDER BY b.id DESC";
        List<Borrow> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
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
     * 查询所有借用记录（管理员用）。
     */
    public List<Borrow> findAll() {
        String sql = "SELECT b.id, b.user_id, b.equipment_id, b.borrow_time, b.expected_return_time, "
                + "b.actual_return_time, b.status, b.admin_remark, b.create_time, "
                + "u.username, u.real_name, e.name AS equipment_name, e.code AS equipment_code "
                + "FROM borrow b "
                + "LEFT JOIN `user` u ON b.user_id = u.id "
                + "LEFT JOIN equipment e ON b.equipment_id = e.id "
                + "ORDER BY b.id DESC";
        List<Borrow> list = new ArrayList<>();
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
     * 根据状态查询借用记录。
     */
    public List<Borrow> findByStatus(String status) {
        String sql = "SELECT b.id, b.user_id, b.equipment_id, b.borrow_time, b.expected_return_time, "
                + "b.actual_return_time, b.status, b.admin_remark, b.create_time, "
                + "u.username, u.real_name, e.name AS equipment_name, e.code AS equipment_code "
                + "FROM borrow b "
                + "LEFT JOIN `user` u ON b.user_id = u.id "
                + "LEFT JOIN equipment e ON b.equipment_id = e.id "
                + "WHERE b.status = ? ORDER BY b.id DESC";
        List<Borrow> list = new ArrayList<>();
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
     * 根据 ID 查询借用记录。
     */
    public Borrow findById(Integer id) {
        String sql = "SELECT b.id, b.user_id, b.equipment_id, b.borrow_time, b.expected_return_time, "
                + "b.actual_return_time, b.status, b.admin_remark, b.create_time, "
                + "u.username, u.real_name, e.name AS equipment_name, e.code AS equipment_code "
                + "FROM borrow b "
                + "LEFT JOIN `user` u ON b.user_id = u.id "
                + "LEFT JOIN equipment e ON b.equipment_id = e.id "
                + "WHERE b.id = ?";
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
     * 新增借用申请。
     */
    public int insert(Borrow borrow) {
        String sql = "INSERT INTO borrow (user_id, equipment_id, expected_return_time, status) VALUES (?, ?, ?, 'PENDING')";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, borrow.getUserId());
            ps.setInt(2, borrow.getEquipmentId());
            ps.setTimestamp(3, Timestamp.valueOf(borrow.getExpectedReturnTime()));
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
        return 0;
    }

    /**
     * 更新借用记录状态（审核通过/拒绝）。
     */
    public int updateStatus(Integer id, String status, String adminRemark) {
        String sql = "UPDATE borrow SET status = ?, admin_remark = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, adminRemark);
            ps.setInt(3, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
        return 0;
    }

    /**
     * 确认归还：更新状态为 RETURNED，记录实际归还时间。
     */
    public int confirmReturn(Integer id) {
        String sql = "UPDATE borrow SET status = 'RETURNED', actual_return_time = NOW() WHERE id = ?";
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

    /**
     * 将已通过且超过预计归还时间、尚未归还的记录标记为逾期。
     * 额外条件：排除已经归还（RETURNED）的记录，避免覆盖。
     *
     * @return 受影响的行数
     */
    public int markOverdue() {
        String sql = "UPDATE borrow SET status = 'OVERDUE' "
                + "WHERE status = 'APPROVED' AND expected_return_time < NOW()";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            int updated = ps.executeUpdate();
            if (updated > 0) {
                System.out.println("[BorrowDAO] markOverdue：标记了 " + updated + " 条逾期记录");
            }
            return updated;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(ps, conn);
        }
        return 0;
    }

    private Borrow mapRow(ResultSet rs) throws SQLException {
        Borrow b = new Borrow();
        b.setId(rs.getInt("id"));
        b.setUserId(rs.getInt("user_id"));
        b.setEquipmentId(rs.getInt("equipment_id"));

        Timestamp borrowTime = rs.getTimestamp("borrow_time");
        if (borrowTime != null) b.setBorrowTime(borrowTime.toLocalDateTime());

        Timestamp expected = rs.getTimestamp("expected_return_time");
        if (expected != null) b.setExpectedReturnTime(expected.toLocalDateTime());

        Timestamp actual = rs.getTimestamp("actual_return_time");
        if (actual != null) b.setActualReturnTime(actual.toLocalDateTime());

        b.setStatus(rs.getString("status"));
        b.setAdminRemark(rs.getString("admin_remark"));

        Timestamp create = rs.getTimestamp("create_time");
        if (create != null) b.setCreateTime(create.toLocalDateTime());

        b.setUsername(rs.getString("username"));
        b.setRealName(rs.getString("real_name"));
        b.setEquipmentName(rs.getString("equipment_name"));
        b.setEquipmentCode(rs.getString("equipment_code"));
        return b;
    }
}
