# Release Notes

## v1.0.1（用户切换基础功能）

发布日期：2026-12-02

### 概述

新增左下角用户信息切换功能：复刻 asset 工程（asset-v1）的 `sys_user` 用户表，布局左下角展示当前用户（姓名/工号/部门），输入 7 位工号即可切换用户；当前项目无登录环节，用户身份由该功能管理。

### 数据库

- 新增 [`sql/2026-12-02_sys_user.sql`](sql/2026-12-02_sys_user.sql)：按 asset 工程 `SysUser` 实体复刻 `sys_user` 表（`utf8mb4`，含 `created_at` / `updated_at`），并附 6 条测试数据

### 后端（java-oldstar-server）

- 新增 `sys_user` 全套分层：`entity/SysUser`、`mapper/SysUserMapper`、`service/SysUserService` + Impl
- 新增 `SysUserController`：`GET /api/sysUser/list`（keyword 模糊搜索工号/姓名/部门）、`GET /api/sysUser/get?userId=`（按工号查询）
- 统一响应对齐目标工程（allstar_backend）：`ResultBean` 改为非泛型（`code=0` 成功 + `msg` 字段），新增 `constants/ErrorEnum` 与 `bean/GlobalExceptionHandler` 全局异常处理

### 前端（web-oldstar-vue）

- 新增 [`src/api/user.js`](web-oldstar-vue/src/api/user.js)：`listSysUser` / `getSysUser` 接口函数
- 新增 `src/store/modules/user.js` 用户模块：当前用户状态持久化（localStorage），表中无此工号时仅记录工号
- 新增 [`src/layout/components/UserBar.vue`](web-oldstar-vue/src/layout/components/UserBar.vue)：左下角用户信息栏（两行式：用户名+工号 / 部门），点击弹出面板，输入工号切换用户并自动预览姓名/部门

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
