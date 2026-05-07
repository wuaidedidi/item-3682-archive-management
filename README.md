# 🗂️ 电子档案管理系统

> **一站式数字化档案管理解决方案** —— 让档案管理从纸质化迈向智能化，实现档案的全生命周期数字化管理。

---

## 🛠 技术栈

- **Frontend**: Vue 3 + Element Plus + Pinia + Vue Router + Vite
- **Backend**: Spring Boot 3 + MyBatis Plus + Spring Security + JWT
- **Database**: H2 embedded database, MySQL compatibility mode

---

## 🏗️ 系统架构

```mermaid
graph LR
    A[用户浏览器] -->|HTTP :3000| B[Nginx 前端]
    B -->|/api 反向代理| C[Spring Boot 后端 :8080]
    C -->|JDBC| D[(H2 内嵌数据库)]
    C -->|文件读写| E[/app/uploads]
```

### 核心模块

| 模块 | 职责 |
|:-----|:-----|
| **认证模块** | 用户登录/注册、JWT Token 签发与校验 |
| **档案管理** | 档案的 CRUD、文件上传/下载、多条件检索 |
| **分类管理** | 档案分类树形结构维护 |
| **借阅管理** | 借阅申请、审批、归还全流程管理 |
| **用户管理** | 用户 CRUD、角色分配、状态管理 |
| **个人中心** | 个人资料修改、密码修改 |
| **仪表盘** | 系统数据统计概览 |

---

## 💾 数据库设计

```mermaid
erDiagram
    sys_user ||--o{ archive : creates
    sys_user ||--o{ borrow_record : borrows
    archive_category ||--o{ archive : categorizes
    archive ||--o{ borrow_record : "is borrowed"

    sys_user {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar role
        tinyint status
    }

    archive_category {
        bigint id PK
        varchar name
        varchar code UK
        bigint parent_id
        int sort
    }

    archive {
        bigint id PK
        varchar archive_no UK
        varchar title
        bigint category_id FK
        varchar file_url
        varchar security_level
        tinyint status
        bigint creator_id FK
    }

    borrow_record {
        bigint id PK
        bigint archive_id FK
        bigint borrower_id FK
        date borrow_date
        date expected_return_date
        tinyint status
        bigint approver_id FK
    }
```

**数据库参数**

| 参数 | 值 |
|:-----|:---|
| Type | H2 |
| Host | 应用内嵌 |
| Port | 无 |
| Database | archive_db |
| Mode | MySQL compatibility |

---

## 🚀 快速启动 (Docker)

1. 确保 Docker 已运行
2. 在本项目同级目录执行：
   ```bash
   docker build -t archive-management .
   docker run --rm -p 3000:3000 -p 8080:8080 archive-management
   ```
3. 看到 `Frontend: http://localhost:3000` 和 Spring Boot 启动日志后访问系统。
4. 访问前端：http://localhost:3000
5. 访问后端：http://localhost:8080

---

## 🔗 服务地址 (Services)

| 服务 | 地址 |
|:-----|:-----|
| **Frontend** | http://localhost:3000 |
| **Backend** | http://localhost:8080 |
| **Database** | 容器内嵌 H2 |

---

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|:-----|:-------|:-----|
| 管理员 | admin | 123456 |
| 普通用户 | user | 123456 |
| 普通用户 | zhangsan | 123456 |
| 普通用户 | lisi | 123456 |

---

## 📷 核心功能

### 1. 登录与注册
- 现代化登录/注册界面
- JWT Token 认证机制
- 路由守卫，未登录自动跳转

### 2. 工作台仪表盘
- 档案总数、可用档案、待审批、用户数等核心指标
- 最近档案快速预览
- 快捷操作入口

### 3. 档案管理
- 档案新增/编辑/删除/查看详情
- 文件上传与下载（支持 PDF、Office、图片等）
- 多条件筛选（标题、分类、密级）
- 一键借阅申请

### 4. 分类管理（管理员）
- 树形结构展示与维护
- 支持多级子分类
- 关联数据保护（有子分类或档案时禁止删除）

### 5. 借阅管理
- 借阅申请 → 审批 → 归还全流程
- 管理员审批（批准/拒绝 + 备注）
- 普通用户查看"我的借阅"记录

### 6. 用户管理（管理员）
- 用户列表、搜索、编辑、删除
- 角色分配（管理员/普通用户，单选）
- 管理员不可修改自身角色与状态
- 密码重置

### 7. 个人中心
- 修改昵称、邮箱、手机号
- 修改密码（旧密码验证）
- 数据实时同步（修改昵称后顶栏同步更新）

---

## 📂 项目结构

```
repo/
├── README.md                    # 项目说明文档
├── frontend/                    # 前端项目
│   ├── nginx.conf               # Nginx 配置（反向代理）
│   ├── package.json             # 前端依赖
│   ├── vite.config.js           # Vite 构建配置
│   └── src/
│       ├── main.js              # 入口文件
│       ├── App.vue              # 根组件
│       ├── router/              # 路由配置 + 路由守卫
│       ├── stores/              # Pinia 状态管理
│       ├── api/                 # API 接口封装
│       ├── utils/               # 工具函数（Axios 拦截器）
│       ├── layouts/             # 布局组件
│       ├── views/               # 页面组件
│       └── styles/              # 全局样式
├── backend/                     # 后端项目
│   ├── settings.xml             # Maven 阿里云镜像配置
│   ├── pom.xml                  # Maven 依赖
│   ├── init.sql                 # MySQL 初始化脚本备份
│   └── src/main/
│       ├── java/com/archive/
│       │   ├── ArchiveManagementApplication.java
│       │   ├── common/          # 通用响应封装
│       │   ├── config/          # 配置类（Security、MyBatisPlus等）
│       │   ├── controller/      # REST 控制器
│       │   ├── dto/             # 数据传输对象
│       │   ├── entity/          # 数据库实体
│       │   ├── exception/       # 全局异常处理
│       │   ├── mapper/          # MyBatis Plus Mapper
│       │   ├── security/        # JWT 认证组件
│       │   └── service/         # 业务逻辑层
│       └── resources/
│           ├── application.yml  # 应用配置
│           ├── schema.sql       # H2 表结构初始化
│           ├── data.sql         # H2 种子数据
│           └── mapper/          # MyBatis XML 映射文件
```

---

## 🔧 专业工程实践

### 1. 日志系统
- 使用 SLF4J + Logback 标准日志框架
- 按模块分级输出（INFO/DEBUG/WARN/ERROR）
- 结构化日志格式，包含时间戳、线程、级别、模块

### 2. 错误处理
- 全局异常处理器 `GlobalExceptionHandler` 统一捕获
- 前端 Axios 拦截器 + 消息去重（2秒内不重复提示）
- 业务错误标记机制，防止重复弹窗
- Token 过期自动跳转登录页

### 3. 数据校验
- 后端：Jakarta Validation + DTO 严格校验
- 前端：Element Plus 表单规则 + 自定义校验器
- 邮箱/手机号：空值允许提交，有值则格式校验

### 4. 接口设计
- RESTful 风格 API
- 统一响应格式 `{code, message, data}`
- 分页查询统一封装 `PageResult`
- 基于角色的接口权限控制 `@PreAuthorize`

### 5. 生产级特性清单

| 维度 | 状态 | 说明 |
|:-----|:----:|:-----|
| 响应式布局 | ✅ | Element Plus 栅格系统适配 |
| 数据初始化 | ✅ | H2 启动自动建表和导入种子数据 |
| 模块化架构 | ✅ | 前后端分离，各层职责清晰 |
| 认证授权 | ✅ | JWT + Spring Security + RBAC |
| 中文支持 | ✅ | 全链路 UTF-8 |
| 文件管理 | ✅ | 多类型文件上传/下载 |
| 关联保护 | ✅ | 删除前检查关联数据，友好提示 |
| 容器化部署 | ✅ | 单 Dockerfile 启动 |
| 密码安全 | ✅ | BCrypt 加密 + 运行时初始化 |
| 数据初始化 | ✅ | 种子数据自动填充，非空库交付 |

---

## 🐳 Docker 镜像源配置

### 使用的镜像

| 技术栈 | 镜像 |
|:-------|:-----|
| Java / 系统环境 | `eclipse-temurin:17-jdk-jammy` |
| Node.js / Nginx / Maven | apt 安装 |

### 加速配置
- **npm**: 淘宝镜像 `https://registry.npmmirror.com`
- **Maven**: 阿里云镜像 `https://maven.aliyun.com/repository/public`

### 注意事项
- 外层 Dockerfile 使用 `npm ci`，需要保留 `frontend/package-lock.json`
- 运行时开放 3000 和 8080 端口
- H2 数据在容器内存中初始化，适合开发和任务复现
