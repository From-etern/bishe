# 个人健康管理系统

基于SpringBoot和Vue 3的个人健康管理平台

## 项目结构

```
.
├── backend/          # SpringBoot后端
│   ├── src/
│   └── pom.xml
├── frontend/         # Vue 3前端
│   ├── src/
│   └── package.json
└── README.md
```

## 技术栈

### 后端
- SpringBoot 2.7.18
- Spring Data JPA
- Spring Security
- MySQL 8.0
- JWT认证
- Lombok
- jqwik (属性测试)

### 前端
- Vue 3
- Vue Router
- Axios
- ECharts
- Element Plus
- Vite

## 环境要求

- JDK 11+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+

## 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE health_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改配置文件 `backend/src/main/resources/application.yml` 中的数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/health_management
    username: your_username
    password: your_password
```

## 启动说明

### 后端启动

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 http://localhost:3000 启动

## API文档

后端API基础路径: `/api`

### 用户相关
- POST `/api/users/register` - 用户注册
- POST `/api/users/login` - 用户登录
- GET `/api/users/profile` - 获取用户信息
- PUT `/api/users/profile` - 更新用户信息

## 开发说明

- 后端使用Spring Security + JWT进行认证
- 前端使用Axios拦截器自动添加Token
- 已配置CORS支持跨域请求
- JPA自动创建数据库表结构

## 测试

运行后端测试：
```bash
cd backend
mvn test
```

## 注意事项

1. 首次运行前请确保MySQL服务已启动
2. 修改JWT密钥（application.yml中的spring.security.jwt.secret）
3. 生产环境请使用更安全的密码加密配置
