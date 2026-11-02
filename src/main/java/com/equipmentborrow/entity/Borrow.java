package com.equipmentborrow.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 借用记录实体类，对应数据库 borrow 表。
 */
public class Borrow {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Integer id;
    private Integer userId;
    private Integer equipmentId;
    private LocalDateTime borrowTime;
    private LocalDateTime expectedReturnTime;
    private LocalDateTime actualReturnTime;
    private String status; // PENDING 待审核 / APPROVED 已通过 / REJECTED 已拒绝 / RETURNED 已归还 / OVERDUE 逾期
    private String adminRemark;
    private LocalDateTime createTime;

    // 以下字段为联表查询的辅助字段（非数据库列）
    private String username;       // 学生用户名
    private String realName;       // 学生真实姓名
    private String equipmentName;  // 设备名称
    private String equipmentCode;  // 设备编号

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Integer equipmentId) {
        this.equipmentId = equipmentId;
    }

    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }

    public LocalDateTime getExpectedReturnTime() {
        return expectedReturnTime;
    }

    public void setExpectedReturnTime(LocalDateTime expectedReturnTime) {
        this.expectedReturnTime = expectedReturnTime;
    }

    public LocalDateTime getActualReturnTime() {
        return actualReturnTime;
    }

    public void setActualReturnTime(LocalDateTime actualReturnTime) {
        this.actualReturnTime = actualReturnTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAdminRemark() {
        return adminRemark;
    }

    public void setAdminRemark(String adminRemark) {
        this.adminRemark = adminRemark;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getEquipmentCode() {
        return equipmentCode;
    }

    public void setEquipmentCode(String equipmentCode) {
        this.equipmentCode = equipmentCode;
    }

    /**
     * 获取状态的中文描述。
     */
    public String getStatusText() {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case "PENDING":
                return "待审核";
            case "APPROVED":
                return "已通过";
            case "REJECTED":
                return "已拒绝";
            case "RETURNED":
                return "已归还";
            case "OVERDUE":
                return "逾期";
            default:
                return status;
        }
    }

    /**
     * 获取格式化后的借用时间字符串，便于 JSP 直接显示。
     */
    public String getBorrowTimeText() {
        return borrowTime == null ? "" : borrowTime.format(FMT);
    }

    /**
     * 获取格式化后的预计归还时间字符串。
     */
    public String getExpectedReturnTimeText() {
        return expectedReturnTime == null ? "" : expectedReturnTime.format(FMT);
    }

    /**
     * 获取格式化后的实际归还时间字符串。
     */
    public String getActualReturnTimeText() {
        return actualReturnTime == null ? "" : actualReturnTime.format(FMT);
    }

    /**
     * 判断是否已逾期（已通过且超过预计归还时间且未归还）。
     */
    public boolean isOverdue() {
        return "APPROVED".equals(status)
                && expectedReturnTime != null
                && LocalDateTime.now().isAfter(expectedReturnTime);
    }
}
