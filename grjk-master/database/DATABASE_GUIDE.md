# 数据库使用指南

## 快速开始

### 1. 初始化数据库

使用完整的初始化脚本创建数据库和所有表：

```bash
mysql -u root -p < database/init_database.sql
```

或者在MySQL客户端中执行：

```sql
source database/init_database.sql;
```

### 2. 测试账户

初始化脚本会创建以下测试账户（所有密码都是 `password`）：

| 用户名 | 角色 | 邮箱 | 说明 |
|--------|------|------|------|
| admin | ADMIN | admin@health.com | 管理员账户 |
| user | USER | user@health.com | 普通用户账户 |
| test1 | USER | test1@health.com | 测试账户1 |
| test2 | USER | test2@health.com | 测试账户2 |
| test3 | USER | test3@health.com | 测试账户3 |

## 数据库结构

### 核心表

1. **users** - 用户表
   - 存储用户基本信息、身体数据
   - 支持角色管理（USER, ADMIN）
   - 记录登录时间

2. **foods** - 食物库表
   - 预置15种常见食物
   - 包含营养成分信息
   - 支持分类管理

3. **diet_records** - 饮食记录表
   - 记录每日饮食
   - 关联食物库
   - 自动计算营养摄入

4. **exercise_records** - 运动记录表
   - 记录运动类型、时长
   - 计算热量消耗
   - 支持强度分级

5. **sleep_records** - 睡眠记录表
   - 记录睡眠时间
   - 评估睡眠质量
   - 统计深浅睡眠

6. **medical_checkups** - 体检记录表
   - 记录15项健康指标
   - 支持历史对比
   - 健康趋势分析

### 管理表

7. **admin_logs** - 管理员日志表
   - 记录管理操作
   - 审计追踪
   - 安全监控

8. **system_stats** - 系统统计表
   - 每日数据统计
   - 用户增长趋势
   - 记录数量统计

## 数据库配置

### application.properties

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/health_management?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8
spring.datasource.username=root
spring.datasource.password=123456
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

## 常用SQL操作

### 查看用户统计

```sql
SELECT 
    role,
    COUNT(*) as count,
    AVG(age) as avg_age
FROM users
GROUP BY role;
```

### 查看记录统计

```sql
SELECT 
    '饮食记录' as type, COUNT(*) as count FROM diet_records
UNION ALL
SELECT '运动记录', COUNT(*) FROM exercise_records
UNION ALL
SELECT '睡眠记录', COUNT(*) FROM sleep_records
UNION ALL
SELECT '体检记录', COUNT(*) FROM medical_checkups;
```

### 查看用户健康数据

```sql
SELECT 
    u.username,
    u.age,
    u.bmi,
    COUNT(DISTINCT d.id) as diet_count,
    COUNT(DISTINCT e.id) as exercise_count,
    COUNT(DISTINCT s.id) as sleep_count,
    COUNT(DISTINCT m.id) as checkup_count
FROM users u
LEFT JOIN diet_records d ON u.id = d.user_id
LEFT JOIN exercise_records e ON u.id = e.user_id
LEFT JOIN sleep_records s ON u.id = s.user_id
LEFT JOIN medical_checkups m ON u.id = m.user_id
GROUP BY u.id;
```

## 备份与恢复

### 备份数据库

```bash
mysqldump -u root -p health_management > backup_$(date +%Y%m%d).sql
```

### 恢复数据库

```bash
mysql -u root -p health_management < backup_20260301.sql
```

## 性能优化

### 已创建的索引

- 用户表：username, email, role, created_at, last_login_time
- 饮食记录：user_id, food_id, record_time, meal_type
- 运动记录：user_id, record_time, exercise_type
- 睡眠记录：user_id, sleep_time
- 体检记录：user_id, checkup_date, created_at
- 管理日志：admin_id, action, created_at, target
- 系统统计：stat_date

### 查询优化建议

1. 使用日期范围查询时，确保使用索引字段
2. 大量数据查询时使用分页
3. 定期清理过期日志数据
4. 使用EXPLAIN分析慢查询

## 数据维护

### 清理测试数据

```sql
-- 清理所有记录（保留用户和食物库）
DELETE FROM diet_records;
DELETE FROM exercise_records;
DELETE FROM sleep_records;
DELETE FROM medical_checkups;
DELETE FROM admin_logs;
```

### 重置自增ID

```sql
ALTER TABLE diet_records AUTO_INCREMENT = 1;
ALTER TABLE exercise_records AUTO_INCREMENT = 1;
ALTER TABLE sleep_records AUTO_INCREMENT = 1;
ALTER TABLE medical_checkups AUTO_INCREMENT = 1;
```

## 故障排除

### 连接失败

1. 检查MySQL服务是否运行
2. 验证用户名和密码
3. 确认数据库已创建
4. 检查防火墙设置

### 字符编码问题

确保数据库、表、连接都使用utf8mb4：

```sql
ALTER DATABASE health_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 权限问题

授予应用程序用户适当权限：

```sql
GRANT ALL PRIVILEGES ON health_management.* TO 'app_user'@'localhost';
FLUSH PRIVILEGES;
```

## 版本历史

- v1.0.0 (2026-03-01): 初始版本，包含所有核心功能表
