# Release Notes

## v1.0.0（脚手架版本）

发布日期：2026-12-01

### 概述

项目脚手架初始版本，包含前后端基础工程骨架，用于后续业务功能开发与 Vue 3 → Vue 2 代码重构迁移。

### 后端（java-oldstar-server）

- Spring Boot 2.1.10 + Java 8 + Maven 基础工程
- 集成 Shiro + JWT 权限框架、MyBatis Plus 3.5.0、PageHelper 分页
- 统一响应 `ResultBean<T>` 与全局异常处理
- 示例接口：`HealthController`（`/api` 前缀）

### 前端（web-oldstar-vue）

- Vue 2.7 + Vue CLI 4 + Element UI 基础工程
- 目录结构对齐目标工程约定：`api/`、`router/`、`store/`、`layout/`、`views/`、`utils/`、`styles/`
- axios 封装（`utils/request.js`）：token 请求头、code 判断、登录失效跳转
- 基础布局组件与示例页面（health、404）

### 其他

- 数据库初始化脚本：`sql/2026-12-01_init.sql`
- 新增 `.gitignore`，排除构建产物、依赖目录与 IDE 配置
