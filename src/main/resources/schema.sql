-- ============================================================
-- 校园实验室设备借用管理系统 - 数据库建表脚本
-- 数据库：MySQL 8.x / 9.x
-- 字符集：utf8mb4
--
-- 表关系：
--   user (1) ──── (N) borrow (N) ──── (1) equipment
--
-- 状态值速查：
--   user.role        : student（学生） / admin（管理员）
--   equipment.status : AVAILABLE（可借用）/ BORROWED（已借出）/ REPAIR（维修中）
--   borrow.status    : PENDING（待审核）/ APPROVED（已通过）/ REJECTED（已拒绝）
--                      RETURNED（已归还）/ OVERDUE（逾期）
-- ============================================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS equipment_borrow
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE equipment_borrow;

-- ------------------------------------------------------------
-- 1. 用户表 user
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名（登录账号）',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码',
    `real_name`   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'student' COMMENT '角色：student=学生，admin=管理员',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 设备表 equipment
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `equipment`;
CREATE TABLE `equipment` (
    `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '设备ID',
    `name`        VARCHAR(100) NOT NULL COMMENT '设备名称',
    `code`        VARCHAR(50)  NOT NULL COMMENT '设备编号',
    `type`        VARCHAR(50)  NOT NULL COMMENT '设备类型',
    `stock`       INT          NOT NULL DEFAULT 1 COMMENT '库存数量',
    `status`      VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE'
        COMMENT '状态：AVAILABLE=可借用，BORROWED=已借出，REPAIR=维修中',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '设备描述',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- ------------------------------------------------------------
-- 3. 借用记录表 borrow
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `borrow`;
CREATE TABLE `borrow` (
    `id`                   INT          NOT NULL AUTO_INCREMENT COMMENT '借用记录ID',
    `user_id`              INT          NOT NULL COMMENT '借用学生ID（外键->user.id）',
    `equipment_id`         INT          NOT NULL COMMENT '设备ID（外键->equipment.id）',
    `borrow_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借用时间',
    `expected_return_time` DATETIME     NOT NULL COMMENT '预计归还时间',
    `actual_return_time`   DATETIME     DEFAULT NULL COMMENT '实际归还时间',
    `status`               VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
        COMMENT '状态：PENDING=待审核，APPROVED=已通过，REJECTED=已拒绝，RETURNED=已归还，OVERDUE=逾期',
    `admin_remark`         VARCHAR(255) DEFAULT NULL COMMENT '管理员审核备注',
    `create_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_equipment_id` (`equipment_id`),
    CONSTRAINT `fk_borrow_user`      FOREIGN KEY (`user_id`)      REFERENCES `user`(`id`),
    CONSTRAINT `fk_borrow_equipment` FOREIGN KEY (`equipment_id`) REFERENCES `equipment`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借用记录表';

-- ============================================================
-- 初始化测试数据
-- ============================================================

-- 管理员账号：admin / 123456
-- 学生账号：student / 123456
INSERT INTO `user` (`username`, `password`, `real_name`, `role`) VALUES
('admin',   '123456', '系统管理员', 'admin'),
('student', '123456', '张同学',     'student');

-- 初始设备数据
INSERT INTO `equipment` (`name`, `code`, `type`, `stock`, `status`, `description`) VALUES
('示波器',     'EQ-001', '电子仪器', 5, 'AVAILABLE', '数字存储示波器，带宽100MHz'),
('万用表',     'EQ-002', '电子仪器', 8, 'AVAILABLE', '数字万用表'),
('笔记本电脑', 'EQ-003', '计算机',   3, 'AVAILABLE', '联想ThinkPad笔记本'),
('投影仪',     'EQ-004', '多媒体',   2, 'AVAILABLE', '便携式投影仪'),
('实验工具箱', 'EQ-005', '工具',     6, 'REPAIR',    '部分工具损坏，维修中');

-- 示例借用记录（含一条逾期记录）
INSERT INTO `borrow` (`user_id`, `equipment_id`, `borrow_time`, `expected_return_time`, `status`) VALUES
(2, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 'OVERDUE'),
(2, 2, DATE_SUB(NOW(), INTERVAL 1 DAY),  DATE_ADD(NOW(), INTERVAL 5 DAY),  'APPROVED');
