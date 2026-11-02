package com.equipmentborrow.entity;

import java.time.LocalDateTime;

/**
 * 设备实体类，对应数据库 equipment 表。
 */
public class Equipment {

    private Integer id;
    private String name;
    private String code;
    private String type;
    private Integer stock;
    private String status; // AVAILABLE 可借用 / BORROWED 已借出 / REPAIR 维修中
    private String description;
    private LocalDateTime createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取状态的中文描述，便于 JSP 显示。
     */
    public String getStatusText() {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case "AVAILABLE":
                return "可借用";
            case "BORROWED":
                return "已借出";
            case "REPAIR":
                return "维修中";
            default:
                return status;
        }
    }
}
