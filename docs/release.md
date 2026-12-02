# Release Notes

## v1.0.1（用户切换基础功能）

发布日期：2026-12-02

### 概述

复刻 asset 工程（asset-v1）的 `sys_user` 用户表，实现前端左下角用户信息栏与工号切换用户的基础功能；同时将统一响应格式对齐目标工程（allstar_backend）。

### 数据库

- 新增 [`sql/2026-12-02_sys_user.sql`](sql/2026-12-02_sys_user.sql)：按 asset 工程 `SysUser` 实体复刻 `sys_user` 表（`utf8mb4`，含 `created_at` / `updated_at`），并附 6 条测试数据
- 字段对应：工号=`user_id`、姓名=`username`、部门=`department`

### 后端（java-oldstar-server）

- 集成 MyBatis Plus 3.5.0、MySQL 8 驱动、Lombok 1.18.30（升级以兼容新 JDK 编译环境）
- 新增 `sys_user` 全套分层：`entity/SysUser`、`mapper/SysUserMapper`、`service/SysUserService` + Impl
- 新增 `SysUserController`：`GET /api/sysUser/list`（keyword 模糊搜索工号/姓名/部门）、`GET /api/sysUser/get?userId=`（按工号查询）
- **统一响应对齐目标工程**：`ResultBean` 改为非泛型（`code=0` 成功 + `msg` 字段，"操作成功！"），新增 `constants/ErrorEnum`（-1/1~15，`9=未登陆异常`）与 `bean/GlobalExceptionHandler`（`@RestControllerAdvice` 全局异常处理）
- `HealthController` 响应格式同步改为 `ResultBean`

### 前端（web-oldstar-vue）

- 新增 [`src/api/user.js`](web-oldstar-vue/src/api/user.js)：`listSysUser` / `getSysUser` 接口函数
- 新增 `src/store/modules/user.js` 用户模块：当前用户状态持久化（localStorage），支持按工号切换，表中无此人时仅记录工号（姓名/部门留空）
- 新增 [`src/layout/components/UserBar.vue`](web-oldstar-vue/src/layout/components/UserBar.vue)：布局左下角用户信息栏，展示姓名 + 部门 + 工号；点击弹出上方小面板（el-popover），输入 7 位工号即可切换用户，输入时自动预览姓名/部门
- [`src/utils/request.js`](web-oldstar-vue/src/utils/request.js) 对齐目标工程拦截器行为：token 请求头、`code === 0/'success'/200/'200'` 视为成功、`code === 9` 登录失效处理、导出/下载接口返回完整 response、错误提示细化（超时/404/401）
- `store/getters.js` 新增 `token`、`currentUser` getter

### 其他

- 新增 [.vscode/settings.json](.vscode/settings.json)：工作区级配置默认 JDK 为 1.8（主程序 Run/Debug 与 Maven 终端均走 JDK 8，不影响其他项目的 JDK 21）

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
