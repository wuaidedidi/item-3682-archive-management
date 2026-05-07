SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS archive_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE archive_db;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT 'admin-管理员, user-普通用户',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 档案分类表
CREATE TABLE IF NOT EXISTS archive_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    parent_id BIGINT DEFAULT 0,
    sort INT DEFAULT 0,
    description VARCHAR(500),
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 档案表
CREATE TABLE IF NOT EXISTS archive (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    archive_no VARCHAR(50) NOT NULL UNIQUE COMMENT '档案编号',
    title VARCHAR(200) NOT NULL COMMENT '档案标题',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    description TEXT COMMENT '档案描述',
    file_url VARCHAR(500) COMMENT '文件路径',
    file_name VARCHAR(200) COMMENT '原始文件名',
    file_size BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
    file_type VARCHAR(20) COMMENT '文件类型',
    security_level VARCHAR(20) DEFAULT '普通' COMMENT '密级: 普通/内部/机密/绝密',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '0-禁用, 1-正常, 2-借出',
    creator_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_category_id (category_id),
    INDEX idx_creator_id (creator_id),
    INDEX idx_archive_no (archive_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 借阅记录表
CREATE TABLE IF NOT EXISTS borrow_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    archive_id BIGINT NOT NULL COMMENT '档案ID',
    borrower_id BIGINT NOT NULL COMMENT '借阅人ID',
    borrow_date DATE COMMENT '借阅日期',
    expected_return_date DATE COMMENT '预计归还日期',
    actual_return_date DATE COMMENT '实际归还日期',
    purpose VARCHAR(500) COMMENT '借阅目的',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-待审批, 1-已借出, 2-已归还, 3-已拒绝',
    remark VARCHAR(500) COMMENT '审批备注',
    approver_id BIGINT COMMENT '审批人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_archive_id (archive_id),
    INDEX idx_borrower_id (borrower_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===== 种子数据 =====

-- 管理员账号 (密码由 DataInitializer 在应用启动时用 BCrypt 重新加密)
INSERT INTO sys_user (username, password, nickname, email, phone, role, status) VALUES
('admin', '$2a$10$placeholder', '系统管理员', 'admin@archive.com', '13800000001', 'admin', 1),
('user', '$2a$10$placeholder', '普通用户', 'user@archive.com', '13800000002', 'user', 1),
('zhangsan', '$2a$10$placeholder', '张三', 'zhangsan@archive.com', '13800000003', 'user', 1),
('lisi', '$2a$10$placeholder', '李四', 'lisi@archive.com', '13800000004', 'user', 1);

-- 档案分类
INSERT INTO archive_category (name, code, parent_id, sort, description) VALUES
('人事档案', 'HR', 0, 1, '员工人事相关档案'),
('财务档案', 'FIN', 0, 2, '财务报表、发票等档案'),
('合同档案', 'CON', 0, 3, '各类合同文件'),
('技术档案', 'TECH', 0, 4, '技术文档、图纸等'),
('行政档案', 'ADM', 0, 5, '行政公文、会议纪要等'),
('入职资料', 'HR-ENTRY', 1, 1, '员工入职相关资料'),
('离职资料', 'HR-LEAVE', 1, 2, '员工离职相关资料'),
('薪资档案', 'HR-SALARY', 1, 3, '薪资调整记录'),
('月度报表', 'FIN-MONTH', 2, 1, '每月财务报表'),
('年度报表', 'FIN-YEAR', 2, 2, '年度财务报表'),
('采购合同', 'CON-BUY', 3, 1, '采购类合同'),
('销售合同', 'CON-SELL', 3, 2, '销售类合同');

-- 档案数据
INSERT INTO archive (archive_no, title, category_id, description, security_level, status, creator_id) VALUES
('DA20240101A1B2C3', '2024年度员工花名册', 1, '包含全公司员工基本信息', '内部', 1, 1),
('DA20240102D4E5F6', '张三入职登记表', 6, '张三入职时提交的个人资料', '普通', 1, 1),
('DA20240103G7H8I9', '2024年1月财务报表', 9, '2024年1月份财务收支明细', '机密', 1, 1),
('DA20240104J0K1L2', '办公设备采购合同', 11, '2024年办公设备集中采购合同', '内部', 1, 1),
('DA20240105M3N4O5', '产品技术规格文档V2.0', 4, '最新版产品技术规格说明书', '普通', 1, 1),
('DA20240106P6Q7R8', '2024年度工作总结', 5, '公司年度工作总结报告', '普通', 1, 1),
('DA20240107S9T0U1', '李四离职交接清单', 7, '李四离职时的工作交接记录', '内部', 1, 1),
('DA20240108V2W3X4', '2023年年度财务报告', 10, '2023年度财务汇总报告', '机密', 1, 1),
('DA20240109Y5Z6A7', '客户服务合同模板', 12, '标准客户服务合同模板', '普通', 1, 1),
('DA20240110B8C9D0', '系统架构设计文档', 4, '系统整体架构设计方案', '内部', 1, 1);

-- 借阅记录
INSERT INTO borrow_record (archive_id, borrower_id, borrow_date, expected_return_date, purpose, status, approver_id, remark) VALUES
(1, 3, '2024-01-15', '2024-02-15', '部门人员统计需要', 1, 1, '已批准'),
(5, 4, '2024-01-20', '2024-02-20', '产品开发参考', 2, 1, '已批准'),
(3, 3, '2024-02-01', '2024-03-01', '季度审计需要', 0, NULL, NULL);

UPDATE borrow_record SET actual_return_date = '2024-02-10' WHERE id = 2;

-- 档案id=1当前已借出，状态应为2
UPDATE archive SET status = 2 WHERE id = 1;
