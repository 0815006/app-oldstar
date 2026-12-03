# Vue 2 脚手架与代码重构迁移规范

## 0. 项目目的与工作流（最重要）
当前工程（tool-vue2）是一套 **Vue 2 脚手架**，用途：
1. 将 Vue 3 工程的代码**重构为 Vue 2 代码**（Options API），在本工程内开发、调试、验证。
2. 重构完成后，通过**手工迁移（古法编程）**，将代码迁移到目标工程 `D:\ProjectDir\app-allstar\原系统\allstar_frontend` 中。
3. **SQL 文件管理**：数据库 SQL 文件统一放在工程根目录的 `sql/` 目录下；需要创建 SQL 时写入该目录，文件名带日期（如 `sql/2026-12-01_init.sql`）。

**迁移目标工程关键信息**（重构时必须对齐，避免迁移返工）：
- **技术栈**：Vue 2.6.10 + vue-router 3.0.2 + Vuex 3.1.0 + Element UI 2.13.2 + axios 0.18.1 + Sass + Vue CLI 4.x（webpack 4）。
- **目录结构**（必须保持一致）：
  - `src/api/`：接口函数集中管理（按业务域拆分文件，如 `user.js`、`task.js`）。
  - `src/router/index.js`：路由集中管理，分 `constantRoutes`（静态路由）与 `asyncRoutes`（权限动态路由），路由 `meta` 支持 `title/icon/roles/noCache` 等。
  - `src/store/`：Vuex，模块化为 `store/modules/`（如 `user.js`、`permission.js`）+ `getters.js`。
  - `src/layout/`：布局组件（`index.vue` 主布局、`empty.vue` 空布局、`layout/components/` 子组件）。
  - `src/views/`：页面，按业务域建子目录（如 `views/baseInfo/`），页面内私有组件放同级 `component/` 子目录（如 `views/baseInfo/component/userForm.vue`）。
  - `src/components/`：跨页面公共组件。
  - `src/utils/`：工具类，`request.js` 为 axios 封装。
  - `src/styles/`：全局样式（`variables.scss`、`mixin.scss`、`element-ui.scss` 等）。
  - `src/filters/`、`src/lang/`（vue-i18n 国际化）、`src/permission.js`（路由守卫）。
- **Axios 封装约定**（对齐原系统 `src/utils/request.js`）：
  - `baseURL` 取自 `process.env.VUE_APP_BASE_API`。
  - 请求拦截器：从 store/cookie 取 token 放入 `config.headers['token']`。
  - 响应拦截器：兼容 `code === 0 / 'success' / 200 / '200'` 视为成功；`code === 9` 视为登录失效，重置 token 并跳转登录页；失败统一 `Message` 错误提示。
  - 文件下载/导出接口按 URL 关键字（如 `export`、`download`）返回完整 `response`。
- **环境变量**：使用 `.env.development` / `.env.production` / `.env.staging`，变量以 `VUE_APP_` 开头。
- **devServer 代理**：在 `vue.config.js` 中按后端服务前缀配置 proxy（如 `/api/auth`、`/aicoding`）。

**重构工作流（AI 执行指令）**：
1. 接收 Vue 3 代码（Composition API / setup / `<script setup>`）后，**必须转换为 Vue 2.6 Options API**：`ref/reactive` → `data()`，`computed` → `computed`，`watch/watchEffect` → `watch`，生命周期 `onMounted` → `mounted`、`onUnmounted` → `beforeDestroy/destroyed`，`provide/inject`、`props`、`emit` 按 Options API 写法转换。
2. 禁止使用 Vue 3 特有 API（`createApp`、`Teleport`、`Suspense`、`defineComponent` 组合式写法等）。
3. UI 组件按 **Element UI 2.13.2** 可用组件重写（不得使用 Element Plus）。
4. 重构后的代码结构、命名、目录位置必须与目标工程（allstar_frontend）约定一致，保证可直接手工迁移。
5. 迁移时只搬运：`views/` 页面、`components/` 组件、`api/` 接口文件、路由与 store 增量配置；脚手架特有代码不得带入目标工程。

---

## 1. 项目基础信息与目录结构
当前工作区是一个基于 **Java 8** 和 **Vue 2.7** 的全栈项目，主要用于内网环境开发与部署。
- **后端目录**：`java-oldstar-server` (Spring Boot 2.1.10.RELEASE, Maven, Java 8)
- **前端目录**：`web-oldstar-vue` (Vue 2.7.16, Vue CLI 4.5, JavaScript, Element UI)

---

## 2. 后端开发规范 (Spring Boot 2.1.x)
你是一个资深的 Java 架构师。在处理后端代码时，必须遵守以下准则：

### 2.1 核心架构
* **基础环境**：使用 **Java 8**，禁止使用 Java 11+ 的新特性（如 `var`、虚拟线程、Record 类等）。
* **权限管理**：统一使用 **Shiro (1.4.0)** 与 **JWT** 实现登录与权限校验。
* **代码风格**：使用 **Lombok** (`@Data`, `@Slf4j`)。
* **JSON 处理**：统一使用 **Fastjson (1.2.83)**。

### 2.2 接口路径规范
* **路径前缀**：所有 Controller 的 `@RequestMapping` **必须以 `/api` 开头**。
* **文档规范**：使用 **Swagger 2 (2.9.2)** 进行接口文档标注。

### 2.3 安全与加密
* **敏感数据**：使用 **Hutool** 提供的加密工具类。
* **配置加密**：数据库密码等敏感配置使用 **Jasypt** 进行加密存储。

### 2.4 持久层与数据库
* **ORM 框架**：使用 **MyBatis Plus 3.5.0**，配合 `LambdaQueryWrapper`。
* **分页插件**：使用 **PageHelper** 实现物理分页。
* **数据库**：MySQL 8.0，字符集 `utf8mb4`。

### 2.5 响应与异常
* **统一响应**：所有 Controller 返回泛型类 `ResultBean<T>`：`{ "code": 200, "message": "success", "data": { ... } }`。
* **全局异常**：通过 `@RestControllerAdvice` 统一捕获异常并封装为 `ResultBean`。

---

## 3. 前端开发规范 (Vue 2 + JS)
你是一个资深的前端架构师。**禁止输出 Vue 3、Composition API (setup) 或 TypeScript**：

### 3.1 语法与 UI
* **核心语法**：必须使用 **Vue 2 Options API**（目标工程为 Vue 2.6.10，脚手架为 Vue 2.7，均只写 Options API）。
* **UI 组件库**：必须使用 **Element UI (2.13.2 ~ 2.15.x)**，禁止使用 Element Plus。
* **组件组织**：
  - 跨页面公共组件放 `src/components/`。
  - 页面专用组件（弹窗、表单等）放对应 `views/<业务域>/component/` 子目录，与目标工程结构保持一致。
* **页面高度**：本项目布局无 StatusBar 底栏，右侧页面底部不得为 statusBar 之类底栏预留留白高度（如 `calc(100vh - 84px)`），页面根容器直接以 `height: 100vh` 贴底撑满。

### 3.2 网络请求与 API 管理
* **API 集中化**：必须在 `src/api/` 目录下创建 **`.js`** 文件统一管理接口函数（按业务域拆分）。
* **接口路径**：请求路径必须与后端 `/api` 前缀保持一致。
* **Axios 封装**：
    * 封装位于 `src/utils/request.js`，行为对齐目标工程（token 请求头、code 判断、导出下载特殊处理）。
    * **拦截器**：需处理 `code !== 200` 的情况并给出提示。

### 3.3 用户身份标识传输规范（7 位工号，对齐 aicode-v1 模式）
* **无登录体系**：所有请求在 HTTP Header 的 **`token`** 字段携带当前操作人的 **7 位工号**（纯数字，如 `1000001`），标记"是谁在操作"。`token` 即工号本身，不是 JWT/Session 凭证，后端不签名校验。请求身份以页面左下角选中的用户工号为准（store 初始化/切换时同步写入 `currentUser.js`）。
* **前端**：`src/utils/currentUser.js` 统一管理（localStorage 存储并校验 `/^\d{7}$/`），axios 请求拦截器统一注入 `config.headers['token'] = getCurrentEmpNo()`。
* **后端**：Controller 统一 `@RequestHeader(value = "token", required = false) String token` 接收，经 `EmpNoUtil.resolveEmpNo(token)` 白名单校验，非法返回 `null` 并拒绝请求；合法工号即 `userId`，用于数据归属与操作留痕。

### 3.4 安全预处理
* **前端加密**：如涉及登录提交，使用 `crypto-js` 对密码进行处理（目标工程使用 crypto-js 3.2.1 / jsencrypt）。

---

## 4. 工程化与工具
* **构建工具**：后端使用 Maven，前端使用 Vue CLI (webpack 4)。
* **工具类**：后端优先使用 **Hutool** 和 **Guava**；前端可用 **dayjs**（日期）、**js-cookie**（cookie）、**nprogress**（进度条）。
* **Excel 处理**：统一使用 **EasyExcel** 或 **Jxls**。

---

## 5. 数据替换与修改逻辑 (AI 执行指令)
1.  **去 Mock 化**：识别页面静态假数据，在 `mounted` 生命周期中调用 `src/api/` 里的 JS 函数获取真实数据。
2.  **加载反馈**：请求期间配合 `v-loading` 增加加载状态。
3.  **重构逻辑**：严禁将代码升级为 Vue 3 或 Java 21，必须保持在 Java 8 和 Vue 2 的技术栈内。

---

## 6. 专属提示
* **生成 SQL**：包含 `created_at` 和 `updated_at` 字段。
* **输出页面**：给出完整的 `.vue` 文件（Template, Script Options API, Style scoped）。
* **迁移输出**：涉及迁移的代码，需明确标注其在目标工程 `allstar_frontend` 中的落位路径（如 `src/views/xxx/index.vue`、`src/api/xxx.js`），并说明需要在 `router/index.js`、`store` 中做的增量修改。
