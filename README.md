# 志愿服务管理系统

这是一个适合课程设计和毕业设计早期阶段的前后端分离项目骨架，基于 `Spring Boot + Vue3 + MySQL`，围绕志愿者、志愿组织、系统管理员三类角色设计。

## 目录说明

- `backend`：Spring Boot 后端工程
- `frontend`：Vue3 前端工程
- `sql`：数据库初始化脚本
- `docs`：项目说明文档

## 已完成的基础骨架

- 后端基础分层、统一返回对象、核心实体类、示例接口
- 前端路由、布局、静态页面骨架
- 初版数据库表结构
- 项目结构说明文档

## 推荐下一步

1. 在 IDEA 中分别以 `backend` 和 `frontend` 打开或导入项目
2. 先执行 `sql/volunteer_system.sql` 创建数据库
3. 修改 `backend/src/main/resources/application.yml` 中的数据库账号密码
4. 再逐步补充登录鉴权、真实数据库操作和页面交互
