-- ============================================================
-- 数据库迁移：活动审核制度 + 报名限制条件
-- 为 activity 表新增审核状态、报名时间窗口、年龄限制、
-- 身份要求、附加条件等字段
-- ============================================================

ALTER TABLE activity
    ADD COLUMN audit_status TINYINT DEFAULT 0 COMMENT '0=待审核 1=已通过 2=已拒绝' AFTER status,
    ADD COLUMN registration_start DATETIME DEFAULT NULL COMMENT '报名开始时间' AFTER end_time,
    ADD COLUMN registration_end DATETIME DEFAULT NULL COMMENT '报名截止时间' AFTER registration_start,
    ADD COLUMN min_age INT DEFAULT NULL COMMENT '年龄下限（含）' AFTER registration_end,
    ADD COLUMN max_age INT DEFAULT NULL COMMENT '年龄上限（含）' AFTER min_age,
    ADD COLUMN identity_requirement VARCHAR(100) DEFAULT NULL COMMENT '身份要求（如：学生、专业人士等）' AFTER max_age,
    ADD COLUMN additional_conditions TEXT DEFAULT NULL COMMENT '附加条件说明（如需自带水杯）' AFTER identity_requirement;

-- 将已有活动设置为审核已通过（兼容旧数据）
UPDATE activity SET audit_status = 1 WHERE audit_status IS NULL OR audit_status = 0;

-- 新增 banner 表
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

-- 新增 feedback 表
CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    volunteer_id BIGINT,
    content TEXT NOT NULL,
    contact VARCHAR(100),
    type VARCHAR(20) DEFAULT 'suggestion',
    status TINYINT DEFAULT 0,
    reply TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);
