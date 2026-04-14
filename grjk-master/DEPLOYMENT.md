# 个人健康管理系统 - 部署文档

## 目录
- [系统要求](#系统要求)
- [环境准备](#环境准备)
- [数据库部署](#数据库部署)
- [后端部署](#后端部署)
- [前端部署](#前端部署)
- [生产环境配置](#生产环境配置)
- [常见问题](#常见问题)

---

## 系统要求

### 硬件要求
- CPU: 2核心及以上
- 内存: 4GB及以上
- 磁盘: 20GB可用空间

### 软件要求
- 操作系统: Windows 10/11, Linux, macOS
- Java: JDK 11 或更高版本
- Node.js: 16.x 或更高版本
- MySQL: 8.0 或更高版本
- Redis: 6.0 或更高版本
- Maven: 3.6 或更高版本

---

## 环境准备

### 1. 安装 Java JDK

**Windows:**
1. 下载 JDK 11+ 安装包
2. 运行安装程序
3. 配置环境变量 `JAVA_HOME`
4. 验证安装：
```bash
java -version
```

**Linux/macOS:**
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-11-jdk

# macOS (使用 Homebrew)
brew install openjdk@11

# 验证安装
java -version
```

### 2. 安装 Maven

**Windows:**
1. 下载 Maven 安装包
2. 解压到指定目录
3. 配置环境变量 `MAVEN_HOME`
4. 验证安装：
```bash
mvn -version
```

**Linux/macOS:**
```bash
# Ubuntu/Debian
sudo apt install maven

# macOS
brew install maven

# 验证安装
mvn -version
```

### 3. 安装 Node.js 和 npm

**Windows:**
1. 下载 Node.js 安装包（推荐 LTS 版本）
2. 运行安装程序
3. 验证安装：
```bash
node -v
npm -v
```

**Linux/macOS:**
```bash
# Ubuntu/Debian
curl -fsSL https://deb.nodesource.com/setup_16.x | sudo -E bash -
sudo apt install -y nodejs

# macOS
brew install node

# 验证安装
node -v
npm -v
```

### 4. 安装 MySQL

**Windows:**
1. 下载 MySQL 安装包
2. 运行安装程序
3. 设置 root 密码
4. 启动 MySQL 服务

**Linux:**
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install mysql-server
sudo mysql_secure_installation

# 启动服务
sudo systemctl start mysql
sudo systemctl enable mysql
```

**macOS:**
```bash
brew install mysql
brew services start mysql
mysql_secure_installation
```

### 5. 安装 Redis

**Windows:**
1. 下载 Redis for Windows (https://github.com/microsoftarchive/redis/releases)
2. 解压到指定目录
3. 运行 `redis-server.exe` 启动服务
4. 验证安装：
```bash
redis-cli ping
# 应返回 PONG
```

**Linux:**
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install redis-server

# 启动服务
sudo systemctl start redis-server
sudo systemctl enable redis-server

# 验证安装
redis-cli ping
```

**macOS:**
```bash
brew install redis
brew services start redis

# 验证安装
redis-cli ping
```

**生产环境配置（推荐）：**
编辑 Redis 配置文件 `/etc/redis/redis.conf`：
```conf
# 设置密码
requirepass your_redis_password

# 绑定地址（生产环境建议只绑定内网）
bind 127.0.0.1

# 最大内存限制
maxmemory 256mb

# 内存淘汰策略
maxmemory-policy allkeys-lru
```

重启 Redis 服务：
```bash
sudo systemctl restart redis-server
```

---

## 数据库部署

### 1. 创建数据库

登录 MySQL：
```bash
mysql -u root -p
```

执行数据库创建脚本：
```sql
source database/01_create_database.sql
```

或者使用命令行：
```bash
mysql -u root -p < database/01_create_database.sql
```

### 2. 添加管理员功能表结构

```bash
mysql -u root -p health_management < database/03_add_admin_features.sql
```

### 3. 创建测试账户（可选）

```bash
mysql -u root -p health_management < database/create_test_accounts.sql
```

测试账户信息：
- 用户名: `admin`
- 密码: `password`
- 角色: 管理员

### 4. 插入测试健康数据（可选）

```bash
mysql -u root -p health_management < database/insert_test_health_data.sql
```

### 5. 验证数据库

```sql
USE health_management;
SHOW TABLES;
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM foods;
SELECT * FROM users WHERE role = 'ADMIN';
```

---

## 后端部署

### 1. 配置数据库连接

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/health_management?useUnicode=true&characterEncoding=utf8mb4&serverTimezone=Asia/Shanghai
    username: root
    password: 你的数据库密码
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 2. 构建后端项目

进入后端目录：
```bash
cd backend
```

清理并构建：
```bash
mvn clean package -DskipTests
```

构建成功后，会在 `target` 目录生成 `health-management-0.0.1-SNAPSHOT.jar`

### 3. 运行后端服务

**开发环境：**
```bash
mvn spring-boot:run
```

**生产环境：**
```bash
java -jar target/health-management-0.0.1-SNAPSHOT.jar
```

**后台运行（Linux/macOS）：**
```bash
nohup java -jar target/health-management-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
```

**Windows 后台运行：**
```bash
start /B java -jar target/health-management-0.0.1-SNAPSHOT.jar
```

### 4. 验证后端服务

访问：http://localhost:8080/api

如果看到 404 页面（而不是连接错误），说明服务已启动。

---

## 前端部署

### 1. 安装依赖

进入前端目录：
```bash
cd frontend
```

安装 npm 依赖：
```bash
npm install
```

如果遇到网络问题，可以使用国内镜像：
```bash
npm install --registry=https://registry.npmmirror.com
```

### 2. 配置 API 地址

编辑 `frontend/src/utils/request.js`，确认 baseURL 配置：

```javascript
const request = axios.create({
  baseURL: '/api',  // 开发环境
  timeout: 10000
})
```

### 3. 开发环境运行

```bash
npm run dev
```

访问：http://localhost:3000

### 4. 生产环境构建

```bash
npm run build
```

构建完成后，静态文件会生成在 `dist` 目录。

### 5. 部署静态文件

**方式1：使用 Nginx**

安装 Nginx：
```bash
# Ubuntu/Debian
sudo apt install nginx

# macOS
brew install nginx
```

配置 Nginx (`/etc/nginx/sites-available/health-management`)：
```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    root /path/to/frontend/dist;
    index index.html;
    
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

启用配置并重启 Nginx：
```bash
sudo ln -s /etc/nginx/sites-available/health-management /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
```

**方式2：使用 Apache**

安装 Apache：
```bash
# Ubuntu/Debian
sudo apt install apache2

# macOS
brew install httpd
```

配置 Apache (`/etc/apache2/sites-available/health-management.conf`)：
```apache
<VirtualHost *:80>
    ServerName your-domain.com
    DocumentRoot /path/to/frontend/dist
    
    <Directory /path/to/frontend/dist>
        Options Indexes FollowSymLinks
        AllowOverride All
        Require all granted
        
        RewriteEngine On
        RewriteBase /
        RewriteRule ^index\.html$ - [L]
        RewriteCond %{REQUEST_FILENAME} !-f
        RewriteCond %{REQUEST_FILENAME} !-d
        RewriteRule . /index.html [L]
    </Directory>
    
    ProxyPass /api http://localhost:8080/api
    ProxyPassReverse /api http://localhost:8080/api
</VirtualHost>
```

启用配置：
```bash
sudo a2ensite health-management
sudo a2enmod rewrite proxy proxy_http
sudo systemctl restart apache2
```

**方式3：使用 Node.js 静态服务器**

安装 serve：
```bash
npm install -g serve
```

运行：
```bash
serve -s dist -l 3000
```

---

## 生产环境配置

### 1. 修改数据库密码

生产环境应使用强密码：
```yaml
spring:
  datasource:
    password: 你的强密码
```

### 2. 修改 JWT 密钥

编辑 `backend/src/main/resources/application.yml`：
```yaml
jwt:
  secret: 你的随机密钥（至少32位）
  expiration: 86400000  # 24小时
```

生成随机密钥：
```bash
# Linux/macOS
openssl rand -base64 32

# 或使用在线工具生成
```

### 3. 配置 CORS（如果前后端分离部署）

编辑 `backend/src/main/java/com/health/config/SecurityConfig.java`：
```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("https://your-domain.com"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

### 4. 配置日志

编辑 `backend/src/main/resources/application.yml`：
```yaml
logging:
  level:
    root: INFO
    com.health: INFO
  file:
    name: logs/health-management.log
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

### 5. 配置数据库连接池

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### 6. 启用 HTTPS（推荐）

**使用 Let's Encrypt 免费证书：**
```bash
# 安装 Certbot
sudo apt install certbot python3-certbot-nginx

# 获取证书
sudo certbot --nginx -d your-domain.com

# 自动续期
sudo certbot renew --dry-run
```

---

## 系统服务配置

### 1. 创建后端系统服务（Linux）

创建服务文件 `/etc/systemd/system/health-management.service`：
```ini
[Unit]
Description=Health Management System Backend
After=mysql.service

[Service]
Type=simple
User=your-user
WorkingDirectory=/path/to/backend
ExecStart=/usr/bin/java -jar /path/to/backend/target/health-management-0.0.1-SNAPSHOT.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启用并启动服务：
```bash
sudo systemctl daemon-reload
sudo systemctl enable health-management
sudo systemctl start health-management
sudo systemctl status health-management
```

### 2. 查看日志

```bash
# 查看服务日志
sudo journalctl -u health-management -f

# 查看应用日志
tail -f /path/to/backend/logs/health-management.log
```

---

## 性能优化

### 1. JVM 参数优化

```bash
java -Xms512m -Xmx2g -XX:+UseG1GC -jar health-management-0.0.1-SNAPSHOT.jar
```

### 2. MySQL 优化

编辑 `/etc/mysql/my.cnf`：
```ini
[mysqld]
max_connections = 200
innodb_buffer_pool_size = 1G
innodb_log_file_size = 256M
query_cache_size = 64M
```

### 3. Nginx 缓存配置

```nginx
location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}
```

---

## 监控和维护

### 1. 健康检查

创建健康检查脚本 `health-check.sh`：
```bash
#!/bin/bash

# 检查后端服务
if curl -f http://localhost:8080/api > /dev/null 2>&1; then
    echo "Backend is running"
else
    echo "Backend is down"
    # 发送告警或重启服务
fi

# 检查数据库
if mysqladmin ping -h localhost -u root -p密码 > /dev/null 2>&1; then
    echo "Database is running"
else
    echo "Database is down"
fi
```

### 2. 定时备份数据库

创建备份脚本 `backup.sh`：
```bash
#!/bin/bash

BACKUP_DIR="/path/to/backups"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/health_management_$DATE.sql"

# 创建备份
mysqldump -u root -p密码 health_management > $BACKUP_FILE

# 压缩备份
gzip $BACKUP_FILE

# 删除7天前的备份
find $BACKUP_DIR -name "*.sql.gz" -mtime +7 -delete

echo "Backup completed: $BACKUP_FILE.gz"
```

添加到 crontab（每天凌晨2点备份）：
```bash
crontab -e
# 添加：
0 2 * * * /path/to/backup.sh
```

### 3. 日志轮转

创建 `/etc/logrotate.d/health-management`：
```
/path/to/backend/logs/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 0644 your-user your-group
}
```

---

## 常见问题

### 1. 后端启动失败

**问题：** 端口被占用
```bash
# 查找占用端口的进程
netstat -ano | findstr :8080  # Windows
lsof -i :8080                  # Linux/macOS

# 杀死进程
taskkill /PID 进程ID /F       # Windows
kill -9 进程ID                 # Linux/macOS
```

**问题：** 数据库连接失败
- 检查数据库是否启动
- 检查用户名密码是否正确
- 检查数据库 URL 是否正确
- 检查防火墙设置

### 2. 前端无法访问后端

**问题：** CORS 错误
- 检查后端 CORS 配置
- 确认前端 API 地址配置正确

**问题：** 404 错误
- 检查后端服务是否启动
- 检查 Nginx/Apache 代理配置

### 3. 中文乱码问题

**数据库乱码：**
```sql
ALTER DATABASE health_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE table_name CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**后端乱码：**
确保 `application.yml` 中配置了正确的字符编码：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/health_management?useUnicode=true&characterEncoding=utf8mb4
```

### 4. 内存不足

增加 JVM 堆内存：
```bash
java -Xms1g -Xmx2g -jar health-management-0.0.1-SNAPSHOT.jar
```

### 5. 构建失败

清理 Maven 缓存：
```bash
mvn clean
rm -rf ~/.m2/repository
mvn install
```

清理 npm 缓存：
```bash
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
```

---

## 安全建议

1. **定期更新依赖包**
   ```bash
   mvn versions:display-dependency-updates
   npm audit fix
   ```

2. **使用强密码**
   - 数据库密码至少16位
   - JWT 密钥至少32位
   - 定期更换密码

3. **启用防火墙**
   ```bash
   # Ubuntu
   sudo ufw enable
   sudo ufw allow 80/tcp
   sudo ufw allow 443/tcp
   sudo ufw allow 22/tcp
   ```

4. **限制数据库访问**
   ```sql
   -- 只允许本地访问
   CREATE USER 'healthapp'@'localhost' IDENTIFIED BY '强密码';
   GRANT ALL PRIVILEGES ON health_management.* TO 'healthapp'@'localhost';
   ```

5. **定期备份**
   - 数据库每天备份
   - 保留至少7天的备份
   - 测试恢复流程

---

## 技术支持

如有问题，请查看：
- 项目文档：`README.md`
- 启动指南：`STARTUP_GUIDE.md`
- 功能说明：`FEATURES.md`
- 测试账户：`TEST_ACCOUNTS.md`

---

## 版本信息

- 系统版本：1.0.0
- 更新日期：2026-02-28
- Java 版本：11+
- Spring Boot 版本：2.7.x
- Vue 版本：3.x
- MySQL 版本：8.0+

---

## 许可证

本项目仅供学习和研究使用。
