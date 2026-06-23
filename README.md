# 学生信息管理系统开发说明

本项目是一个前后端分离的学生信息管理系统，目录结构如下：

```text
student_manager/
  backend/   Spring Boot 后端
  frontend/  Vue 3 前端
  docs/      功能说明、数据库说明、部署说明和数据备份
```

## 技术栈

- 后端：Java 17、Spring Boot 3、Spring Security、Spring Data JPA、Spring Session、MySQL、Redis
- 前端：Vue 3、Vite、Vue Router、Pinia、Axios、Element Plus
- 数据库：MySQL 存储业务数据，Redis 存储登录会话和登录限制状态

## 主要模块

- 认证登录：账号密码登录、退出登录、当前用户信息。
- 角色权限：管理员、教师、学生三种身份，前端菜单和后端接口均按角色控制。
- 管理员端：系统概览、用户管理、学生管理、班级管理、课程管理、成绩管理、操作日志、数据导出。
- 教师端：教学概览、学生查询、班级信息、授课课程、成绩录入。
- 学生端：学习首页、个人信息、我的课程、我的成绩。

## 本地开发启动

后端默认读取环境变量，没有设置时使用 `application.yml` 中的默认值。开发时推荐使用本地 MySQL 和 Redis。

```powershell
cd backend
$env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/student_manager?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '你的MySQL密码'
$env:REDIS_HOST = 'localhost'
$env:REDIS_PORT = '6379'
.\mvnw.cmd spring-boot:run
```

```powershell
cd frontend
npm install
npm run dev
```

访问地址：

- 前端：`http://localhost:5173`
- 后端：`http://localhost:8080`

## 默认账号

- 管理员：`admin / Admin@123456`
- 教师：`teacher / Teacher@123456`
- 学生：`student / Student@123456`

## 常用命令

后端编译：

```powershell
cd backend
.\mvnw.cmd -DskipTests compile
```

前端构建：

```powershell
cd frontend
npm run build
```

导入随项目提供的数据备份：

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p < docs/student_manager_data.sql
```

## 提交说明

仓库提交时保留源码、文档、`package-lock.json`、Maven Wrapper 和 SQL 数据备份即可。`frontend/node_modules/`、`frontend/dist/`、`backend/target/`、日志文件和本地配置文件已在 `.gitignore` 中忽略。
