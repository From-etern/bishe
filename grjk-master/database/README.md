# 数据库文件说明

## 推荐使用

### 🚀 快速初始化（推荐）

使用完整的初始化脚本一次性创建所有表和测试数据：

```bash
mysql -u root -p < database/init_database.sql
```

这个脚本包含：
- ✅ 创建数据库
- ✅ 创建所有8个表（用户、食物、饮食、运动、睡眠、体检、日志、统计）
- ✅ 创建所有索引
- ✅ 插入测试用户（5个）
- ✅ 插入食物库数据（15种）
- ✅ 插入体检测试数据

**测试账户（密码都是 `password`）：**
- `admin` - 管理员
- `user` - 普通用户
- `test1`, `test2`, `test3` - 测试用户

## 文件列表

### 主要文件

| 文件 | 说明 | 用途 |
|------|------|------|
| **init_database.sql** | 完整初始化脚本 | ⭐ 推荐使用，一键初始化 |
| **DATABASE_GUIDE.md** | 数据库使用指南 | 详细的使用说明和维护指南 |

### 历史文件（可选）

以下文件是开发过程中的增量脚本，如果已使用 `init_database.sql`，则不需要执行：

| 文件 | 说明 |
|------|------|
| 01_create_database.sql | 基础表结构 |
| 03_add_admin_features.sql | 管理功能表 |
| 04_add_medical_checkup.sql | 体检记录表 |
| create_test_accounts.sql | 测试账户 |
| insert_test_health_data.sql | 测试健康数据 |
| insert_test_checkup_data.sql | 测试体检数据 |

## 数据库结构

### 表结构概览

```
health_management/
├── users                 # 用户表（5条测试数据）
├── foods                 # 食物库（15种食物）
├── diet_records          # 饮食记录
├── exercise_records      # 运动记录
├── sleep_records         # 睡眠记录
├── medical_checkups      # 体检记录（2条测试数据）
├── admin_logs            # 管理员日志
└── system_stats          # 系统统计
```

### 关系图

```
users (用户)
  ├─→ diet_records (饮食记录)
  ├─→ exercise_records (运动记录)
  ├─→ sleep_records (睡眠记录)
  ├─→ medical_checkups (体检记录)
  └─→ admin_logs (管理日志)

foods (食物库)
  └─→ diet_records (饮食记录)
```

## 使用步骤

### 1. 初始化数据库

```bash
# 方式1: 命令行执行
mysql -u root -p < database/init_database.sql

# 方式2: MySQL客户端
mysql -u root -p
source database/init_database.sql;
```

### 2. 验证安装

```sql
USE health_management;

-- 查看所有表
SHOW TABLES;

-- 查看用户数量
SELECT COUNT(*) FROM users;

-- 查看食物库数量
SELECT COUNT(*) FROM foods;
```

### 3. 配置应用

在 `backend/src/main/resources/application.properties` 中配置：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/health_management
spring.datasource.username=root
spring.datasource.password=你的密码
```

## 数据维护

### 备份数据库

```bash
mysqldump -u root -p health_management > backup.sql
```

### 重置数据库

```bash
# 删除数据库
mysql -u root -p -e "DROP DATABASE IF EXISTS health_management;"

# 重新初始化
mysql -u root -p < database/init_database.sql
```

### 清理测试数据

```sql
-- 只清理记录，保留用户和食物库
DELETE FROM diet_records;
DELETE FROM exercise_records;
DELETE FROM sleep_records;
DELETE FROM medical_checkups;
DELETE FROM admin_logs;
```

## 常见问题

### Q: 如何修改管理员密码？

A: 在数据库中执行：

```sql
UPDATE users 
SET password_hash = '$2a$10$新的BCrypt哈希' 
WHERE username = 'admin';
```

### Q: 如何添加新的食物？

A: 插入新记录：

```sql
INSERT INTO foods (name, category, calories, protein, fat, carbohydrate, fiber)
VALUES ('食物名', '分类', 热量, 蛋白质, 脂肪, 碳水, 纤维);
```

### Q: 数据库占用空间太大怎么办？

A: 定期清理旧数据：

```sql
-- 删除3个月前的记录
DELETE FROM diet_records WHERE record_time < DATE_SUB(NOW(), INTERVAL 3 MONTH);
DELETE FROM exercise_records WHERE record_time < DATE_SUB(NOW(), INTERVAL 3 MONTH);
DELETE FROM sleep_records WHERE sleep_time < DATE_SUB(NOW(), INTERVAL 3 MONTH);
```

## 技术支持

详细的数据库使用说明请参考：`DATABASE_GUIDE.md`

包含内容：
- 完整的表结构说明
- 常用SQL查询示例
- 性能优化建议
- 故障排除指南
