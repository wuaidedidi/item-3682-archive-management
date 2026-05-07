CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'user',
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS archive_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    parent_id BIGINT DEFAULT 0,
    sort INT DEFAULT 0,
    description VARCHAR(500),
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME,
    update_time DATETIME,
    deleted TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS archive (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    archive_no VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    category_id BIGINT NOT NULL,
    description TEXT,
    file_url VARCHAR(500),
    file_name VARCHAR(200),
    file_size BIGINT DEFAULT 0,
    file_type VARCHAR(20),
    security_level VARCHAR(20) DEFAULT '普通',
    status TINYINT NOT NULL DEFAULT 1,
    creator_id BIGINT,
    create_time DATETIME,
    update_time DATETIME,
    deleted TINYINT NOT NULL DEFAULT 0,
    INDEX idx_category_id (category_id),
    INDEX idx_creator_id (creator_id),
    INDEX idx_archive_no (archive_no)
);

CREATE TABLE IF NOT EXISTS borrow_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    archive_id BIGINT NOT NULL,
    borrower_id BIGINT NOT NULL,
    borrow_date DATE,
    expected_return_date DATE,
    actual_return_date DATE,
    purpose VARCHAR(500),
    status TINYINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),
    approver_id BIGINT,
    create_time DATETIME,
    update_time DATETIME,
    INDEX idx_archive_id (archive_id),
    INDEX idx_borrower_id (borrower_id)
);
