package com.equipmentborrow.entity;

import java.time.LocalDateTime;

/**
 * 用户实体类，对应数据库 user 表。
 */
public class User {

    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String role; // student 学生 / admin 管理员
    private LocalDateTime createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /**
     * 是否为管理员。
     */
    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
