-- ============================================
-- 个人健康管理系统 - 完整数据库初始化脚本
-- ============================================
-- 版本: 1.0.0
-- 创建日期: 2026-03-01
-- 说明: 包含所有表结构、索引、测试数据
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS health_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE health_management;

-- ============================================
-- 1. 用户表
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: USER, ADMIN',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE, INACTIVE, BANNED',
    age INT COMMENT '年龄',
    gender VARCHAR(10) COMMENT '性别: MALE, FEMALE, OTHER',
    height DECIMAL(5,2) COMMENT '身高(cm)',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    bmi DECIMAL(5,2) COMMENT 'BMI指数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_created_at (created_at),
    INDEX idx_last_login (last_login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 食物库表
-- ============================================
CREATE TABLE IF NOT EXISTS foods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '食物名称',
    category VARCHAR(50) COMMENT '分类',
    calories DECIMAL(10,2) NOT NULL COMMENT '热量(kcal/100g)',
    protein DECIMAL(10,2) COMMENT '蛋白质(g/100g)',
    fat DECIMAL(10,2) COMMENT '脂肪(g/100g)',
    carbohydrate DECIMAL(10,2) COMMENT '碳水化合物(g/100g)',
    fiber DECIMAL(10,2) COMMENT '膳食纤维(g/100g)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食物库表';

-- ============================================
-- 3. 饮食记录表
-- ============================================
CREATE TABLE IF NOT EXISTS diet_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    food_id BIGINT NOT NULL COMMENT '食物ID',
    meal_type VARCHAR(20) NOT NULL COMMENT '餐次: BREAKFAST, LUNCH, DINNER, SNACK',
    amount DECIMAL(10,2) NOT NULL COMMENT '食用量(g)',
    calories DECIMAL(10,2) NOT NULL COMMENT '摄入热量(kcal)',
    protein DECIMAL(10,2) COMMENT '蛋白质(g)',
    fat DECIMAL(10,2) COMMENT '脂肪(g)',
    carbohydrate DECIMAL(10,2) COMMENT '碳水化合物(g)',
    record_time TIMESTAMP NOT NULL COMMENT '记录时间',
    notes TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (food_id) REFERENCES foods(id),
    INDEX idx_user_id (user_id),
    INDEX idx_food_id (food_id),
    INDEX idx_record_time (record_time),
    INDEX idx_meal_type (meal_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食记录表';

-- ============================================
-- 4. 运动记录表
-- ============================================
CREATE TABLE IF NOT EXISTS exercise_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    exercise_type VARCHAR(50) NOT NULL COMMENT '运动类型',
    duration INT NOT NULL COMMENT '运动时长(分钟)',
    calories_burned DECIMAL(10,2) COMMENT '消耗热量(kcal)',
    intensity VARCHAR(20) COMMENT '强度: LOW, MEDIUM, HIGH',
    distance DECIMAL(10,2) COMMENT '距离(km)',
    record_time TIMESTAMP NOT NULL COMMENT '记录时间',
    notes TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_record_time (record_time),
    INDEX idx_exercise_type (exercise_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动记录表';

-- ============================================
-- 5. 睡眠记录表
-- ============================================
CREATE TABLE IF NOT EXISTS sleep_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    sleep_time TIMESTAMP NOT NULL COMMENT '入睡时间',
    wake_time TIMESTAMP NOT NULL COMMENT '起床时间',
    duration DECIMAL(5,2) NOT NULL COMMENT '睡眠时长(小时)',
    quality VARCHAR(20) COMMENT '睡眠质量: POOR, FAIR, GOOD, EXCELLENT',
    deep_sleep_duration DECIMAL(5,2) COMMENT '深度睡眠时长(小时)',
    light_sleep_duration DECIMAL(5,2) COMMENT '浅度睡眠时长(小时)',
    awake_count INT COMMENT '醒来次数',
    notes TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_sleep_time (sleep_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='睡眠记录表';

-- ============================================
-- 6. 体检记录表
-- ============================================
CREATE TABLE IF NOT EXISTS medical_checkups (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    checkup_date DATE NOT NULL COMMENT '体检日期',
    hospital VARCHAR(200) COMMENT '体检医院',
    blood_pressure_high INT COMMENT '收缩压(mmHg)',
    blood_pressure_low INT COMMENT '舒张压(mmHg)',
    heart_rate INT COMMENT '心率(次/分)',
    blood_sugar DECIMAL(5,2) COMMENT '血糖(mmol/L)',
    cholesterol DECIMAL(5,2) COMMENT '总胆固醇(mmol/L)',
    triglycerides DECIMAL(5,2) COMMENT '甘油三酯(mmol/L)',
    hdl_cholesterol DECIMAL(5,2) COMMENT '高密度脂蛋白(mmol/L)',
    ldl_cholesterol DECIMAL(5,2) COMMENT '低密度脂蛋白(mmol/L)',
    hemoglobin DECIMAL(5,2) COMMENT '血红蛋白(g/L)',
    white_blood_cells DECIMAL(5,2) COMMENT '白细胞(10^9/L)',
    platelets DECIMAL(5,2) COMMENT '血小板(10^9/L)',
    alt INT COMMENT '谷丙转氨酶(U/L)',
    ast INT COMMENT '谷草转氨酶(U/L)',
    creatinine DECIMAL(5,2) COMMENT '肌酐(μmol/L)',
    uric_acid DECIMAL(5,2) COMMENT '尿酸(μmol/L)',
    notes TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_checkup_date (checkup_date),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体检记录表';

-- ============================================
-- 7. 管理员日志表
-- ============================================
CREATE TABLE IF NOT EXISTS admin_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_id BIGINT NOT NULL COMMENT '管理员ID',
    action VARCHAR(100) NOT NULL COMMENT '操作类型',
    target_type VARCHAR(50) COMMENT '目标类型: USER, RECORD, SYSTEM',
    target_id BIGINT COMMENT '目标ID',
    description TEXT COMMENT '操作描述',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_admin_id (admin_id),
    INDEX idx_action (action),
    INDEX idx_created_at (created_at),
    INDEX idx_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员操作日志表';

-- ============================================
-- 8. 系统统计表
-- ============================================
CREATE TABLE IF NOT EXISTS system_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stat_date DATE NOT NULL UNIQUE COMMENT '统计日期',
    total_users INT NOT NULL DEFAULT 0 COMMENT '总用户数',
    new_users INT NOT NULL DEFAULT 0 COMMENT '新增用户数',
    active_users INT NOT NULL DEFAULT 0 COMMENT '活跃用户数',
    total_records INT NOT NULL DEFAULT 0 COMMENT '总记录数',
    new_records INT NOT NULL DEFAULT 0 COMMENT '新增记录数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_stat_date (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统统计表';

-- ============================================
-- 插入测试数据
-- ============================================

-- 插入测试用户 (密码都是: password)
INSERT INTO users (username, password_hash, email, role, age, gender, height, weight, bmi) VALUES
('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'admin@health.com', 'ADMIN', 30, 'MALE', 175.0, 70.0, 22.86),
('user', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'user@health.com', 'USER', 25, 'FEMALE', 165.0, 55.0, 20.20),
('test1', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'test1@health.com', 'USER', 28, 'MALE', 178.0, 75.0, 23.67),
('test2', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'test2@health.com', 'USER', 32, 'FEMALE', 160.0, 52.0, 20.31),
('test3', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'test3@health.com', 'USER', 27, 'MALE', 172.0, 68.0, 22.99);

-- 插入食物数据
INSERT INTO foods (name, category, calories, protein, fat, carbohydrate, fiber) VALUES
('米饭', '主食', 116, 2.6, 0.3, 25.9, 0.3),
('馒头', '主食', 223, 7.0, 1.1, 47.0, 1.2),
('面条', '主食', 137, 4.5, 0.5, 28.5, 1.2),
('鸡蛋', '蛋类', 144, 13.3, 8.8, 2.8, 0),
('牛奶', '乳制品', 54, 3.0, 3.2, 3.4, 0),
('鸡胸肉', '肉类', 133, 19.4, 5.0, 2.5, 0),
('牛肉', '肉类', 125, 20.0, 2.3, 2.0, 0),
('猪肉', '肉类', 143, 20.3, 6.2, 1.5, 0),
('鱼肉', '肉类', 104, 17.6, 3.4, 0, 0),
('西兰花', '蔬菜', 36, 4.1, 0.6, 4.3, 1.6),
('番茄', '蔬菜', 15, 0.9, 0.2, 3.3, 1.2),
('黄瓜', '蔬菜', 15, 0.8, 0.2, 2.9, 0.5),
('苹果', '水果', 52, 0.2, 0.2, 13.8, 2.4),
('香蕉', '水果', 91, 1.4, 0.2, 22.8, 1.2),
('橙子', '水果', 48, 0.8, 0.2, 11.8, 2.0);

-- 插入体检记录测试数据
INSERT INTO medical_checkups (user_id, checkup_date, hospital, blood_pressure_high, blood_pressure_low, heart_rate, blood_sugar, cholesterol, triglycerides, hdl_cholesterol, ldl_cholesterol, hemoglobin, white_blood_cells, platelets, alt, ast, creatinine, uric_acid, notes) VALUES
(2, '2026-01-15', '市人民医院', 120, 80, 72, 5.2, 4.8, 1.5, 1.3, 2.8, 145, 6.5, 220, 25, 28, 75, 320, '体检结果正常'),
(2, '2025-07-20', '市人民医院', 118, 78, 70, 5.0, 4.6, 1.4, 1.4, 2.6, 142, 6.2, 215, 23, 26, 72, 310, '各项指标良好');

-- 插入系统统计数据
INSERT INTO system_stats (stat_date, total_users, new_users, active_users, total_records, new_records) VALUES
(CURDATE(), 5, 0, 2, 0, 0);

-- ============================================
-- 完成
-- ============================================
SELECT '数据库初始化完成！' AS message;
SELECT CONCAT('总用户数: ', COUNT(*)) AS user_count FROM users;
SELECT CONCAT('食物库数量: ', COUNT(*)) AS food_count FROM foods;
SELECT CONCAT('体检记录数: ', COUNT(*)) AS checkup_count FROM medical_checkups;
