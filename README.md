# 微光志愿平台

> 汇聚微光，照亮他人 —— 让每一份善意都有回响

**微光志愿平台**是一个面向志愿者、志愿组织和系统管理员的全栈志愿服务管理系统，基于 **Spring Boot 3 + Vue 3 + MySQL** 构建。项目骨架完整，覆盖活动发布、报名审核、签到签退、工时统计、申诉审批等核心业务闭环，适合作为**课程设计**或**毕业设计**的起点项目。

---

## 目录

- [技术栈](#技术栈)
- [功能概览](#功能概览)
- [快速启动](#快速启动)
- [项目结构](#项目结构)
- [数据库](#数据库)
- [接口概览](#接口概览)
- [演示账号](#演示账号)
- [下一步计划](#下一步计划)

---

## 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| **后端** | Java 17 + Spring Boot 3.3.5 | 基础框架 |
| | MyBatis-Plus 3.5.7 | ORM |
| | MySQL 8 | 数据库 |
| | Maven | 构建工具 |
| **前端** | Vue 3 (Composition API) | 前端框架 |
| | Vite 5 | 构建工具 |
| | Pinia 2 | 状态管理 |
| | Vue Router 4 | 路由 |
| | Axios 1.7 | HTTP 请求 |
| **认证** | UUID Token + MD5 | 登录鉴权 |

---

## 功能概览

### 志愿者 (Volunteer)

- 浏览活动大厅，按分类/关键词搜索
- 报名参加活动
- 查看报名记录与审核进度
- 签到/签退，记录服务时长
- 对工时记录发起申诉
- 查看平台公告
- 编辑个人信息

### 志愿组织 (Organization)

- 管理后台概览，查看统计数据
- 创建/编辑/删除活动
- 发布/下架活动（发布后需管理员审核）
- 审核志愿者报名申请
- 查看考勤记录，手动签到/签退
- 修改实际服务时长
- 审核工时申诉
- 按活动查看统计数据（报名数、通过数、签到数、工时）

### 系统管理员 (Admin)

- 平台概览仪表盘
- 审核志愿组织注册（通过/驳回）
- 管理用户（启用/禁用/删除）
- 审核活动（通过/驳回/删除）
- 发布/编辑/删除公告
- 管理首页轮播图 (Banner)
- 处理用户反馈
- 审核工时申诉

---

## 快速启动

### 前置要求

- JDK 17+
- Node.js 18+
- MySQL 8+
- Maven 3.6+

### 1. 初始化数据库

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE volunteer_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 导入建表脚本
mysql -u root -p volunteer_system < sql/volunteer_system.sql

# 导入迁移脚本（新增字段、反馈表、轮播图表等）
mysql -u root -p volunteer_system < sql/migration_001.sql

# 可选：导入演示数据
mysql -u root -p volunteer_system < sql/seed_activities.sql
```

### 2. 启动后端

```bash
cd backend

# 修改 application.yml 中的数据库账号密码
# src/main/resources/application.yml

mvn spring-boot:run
```

后端默认启动在 `http://localhost:10086`。

### 3. 启动前端

```bash
cd frontend

npm install
npm run dev
```

前端默认启动在 `http://localhost:5173`，已配置代理转发 `/api` 请求到后端。

---

## 项目结构

```
volunteer/
├── backend/                          # Spring Boot 后端
│   └── src/main/java/com/volunteer/system/
│       ├── common/                   # 公共组件
│       │   ├── enums/               # 枚举（角色类型）
│       │   └── result/              # 统一响应体 + 全局异常处理
│       ├── config/                   # 配置（MyBatis-Plus、启动初始化）
│       ├── controller/               # 接口层（10 个 Controller）
│       ├── dto/                      # 请求对象
│       ├── entity/                   # 实体类（8 个）
│       ├── mapper/                   # MyBatis-Plus Mapper
│       ├── service/                  # 服务层接口 + 实现
│       └── vo/                       # 响应对象（17 个）
├── frontend/                         # Vue 3 前端
│   └── src/
│       ├── api/                      # API 封装（Axios 实例 + 接口模块）
│       ├── stores/                   # Pinia 状态管理
│       ├── router/                   # 路由（含角色守卫）
│       ├── layout/                   # 布局组件（公共/管理员/组织）
│       ├── views/                    # 页面
│       │   ├── auth/                # 登录注册
│       │   ├── home/                # 首页（轮播、活动、公告、统计）
│       │   ├── dashboard/           # 志愿者工作台
│       │   ├── activity/            # 活动详情
│       │   ├── application/         # 报名记录
│       │   ├── notice/              # 公告
│       │   ├── workhour/            # 工时管理
│       │   ├── profile/             # 个人中心
│       │   ├── recruit/             # 招募管理
│       │   ├── organization/        # 组织审核
│       │   ├── org/                 # 组织端页面（9 个）
│       │   └── admin/               # 管理端页面（8 个）
│       └── assets/                   # 全局样式
├── sql/                              # 数据库脚本
│   ├── volunteer_system.sql         # 初始建表（8 张表）
│   ├── migration_001.sql            # 迁移：新增字段 + 轮播图/反馈表
│   └── seed_activities.sql          # 演示数据
└── docs/                             # 文档
```

---

## 数据库

8 张核心表：

| 表名 | 说明 |
|------|------|
| `sys_user` | 用户账号（志愿者/组织/管理员） |
| `organization` | 组织信息（关联用户、资质、审核状态） |
| `activity` | 活动（分类、时间、人数、年龄限制） |
| `activity_application` | 报名记录 |
| `attendance_record` | 考勤（签到/签退、实际时长） |
| `work_hour_appeal` | 工时申诉 |
| `notice` | 公告 |
| `banner` | 轮播图（迁移后新增） |
| `feedback` | 用户反馈（迁移后新增） |

---

## 接口概览

| 路径 | 说明 |
|------|------|
| `GET /api/public/*` | 公共接口（无需登录：轮播图、活动、公告、统计、反馈提交） |
| `POST /api/auth/login` | 登录 |
| `POST /api/auth/register` | 注册 |
| `GET/POST/PUT/DELETE /api/admin/*` | 管理端接口 |
| `GET/POST /api/volunteer/*` | 志愿者端接口 |
| `GET/POST/PUT /api/org/*` | 组织端接口 |

---

## 演示账号

启动时自动初始化（密码统一为 `123456`）：

| 用户名 | 角色 | 说明 |
|--------|------|------|
| `admin01` | 系统管理员 | 平台管理 |
| `org001` | 志愿组织 | 组织管理端 |
| `volunteer01` | 志愿者 | 活动报名、签到 |

---

## 下一步计划

### 短期（安全与基础完善）

1. **密码加密升级** —— 将 MD5 替换为 BCrypt/Spring Security 加密
2. **请求鉴权拦截器** —— 实现 `HandlerInterceptor`，统一校验 token，防止未授权访问
3. **JWT 替代 UUID Token** —— 携带角色信息，减少数据库查询
4. **参数校验优化** —— 补齐 DTO 层校验注解，统一返回校验错误信息

### 中期（功能增强）

5. **个人中心头像上传** —— 支持文件上传与预览
6. **活动图片/附件** —— 活动详情支持上传封面图和附件
7. **消息通知系统** —— 报名审核结果、活动提醒等站内通知
8. **工时导出** —— 支持导出为 Excel/PDF，便于学校或组织存档
9. **密码修改与找回** —— 邮箱/手机验证码找回密码
10. **分页加载优化** —— 列表页接入分页组件，提升大数据量下的体验

### 长期（扩展方向）

11. **Spring Security + RBAC 权限体系** —— 替换简单角色判断，支持更细粒度的权限控制
12. **单元测试与集成测试** —— 关键业务接口补充测试用例
13. **Docker 部署** —— 提供 Docker Compose 一键部署
14. **移动端适配/小程序** —— 基于现有 API 开发微信小程序或移动端
15. **数据可视化** —— 接入 ECharts，丰富管理端统计图表
16. **国际化 (i18n)** —— 支持中英文切换
