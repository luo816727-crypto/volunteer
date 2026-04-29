CREATE DATABASE IF NOT EXISTS volunteer_system DEFAULT CHARACTER SET utf8mb4;

USE volunteer_system;

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS organization (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    license_no VARCHAR(100),
    contact_name VARCHAR(50),
    contact_phone VARCHAR(20),
    address VARCHAR(255),
    introduction TEXT,
    audit_status TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    organization_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    location VARCHAR(255),
    recruit_number INT DEFAULT 0,
    service_hours DECIMAL(6,2) DEFAULT 0,
    start_time DATETIME,
    end_time DATETIME,
    registration_start DATETIME COMMENT '报名开始时间',
    registration_end DATETIME COMMENT '报名截止时间',
    min_age INT COMMENT '年龄下限（含）',
    max_age INT COMMENT '年龄上限（含）',
    identity_requirement VARCHAR(100) COMMENT '身份要求',
    additional_conditions TEXT COMMENT '附加条件说明',
    content TEXT,
    status TINYINT DEFAULT 0 COMMENT '0=草稿 1=已发布',
    audit_status TINYINT DEFAULT 0 COMMENT '0=待审核 1=已通过 2=已拒绝',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS activity_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    activity_id BIGINT NOT NULL,
    volunteer_id BIGINT NOT NULL,
    audit_status TINYINT DEFAULT 0 COMMENT '0=待审核 1=已通过 2=已拒绝',
    audit_msg VARCHAR(255) DEFAULT NULL COMMENT '审核消息/备注',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS attendance_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    activity_id BIGINT NOT NULL,
    volunteer_id BIGINT NOT NULL,
    sign_in_time DATETIME,
    sign_out_time DATETIME,
    actual_hours DECIMAL(6,2) DEFAULT 0,
    abnormal_flag TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS work_hour_appeal (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attendance_id BIGINT NOT NULL,
    volunteer_id BIGINT NOT NULL,
    reason VARCHAR(255),
    status TINYINT DEFAULT 0,
    audit_remark VARCHAR(255),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    content TEXT,
    publisher_id BIGINT NOT NULL,
    status TINYINT DEFAULT 1,
    publish_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS banner (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    subtitle VARCHAR(200),
    image_url VARCHAR(255),
    link_url VARCHAR(255),
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    volunteer_id BIGINT,
    content TEXT NOT NULL,
    contact VARCHAR(100),
    type VARCHAR(20) DEFAULT 'suggestion' COMMENT 'suggestion/complaint',
    status TINYINT DEFAULT 0 COMMENT '0=待处理 1=已处理',
    reply TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);
