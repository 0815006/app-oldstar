# 重构 Wiki 在线文档功能 — 改造方案

> 源功能来自 `D:\ProjectDir\app-voyage`（Vue 3 + Element Plus + TS / Spring Boot 3）。
> 本方案将其重构迁移至当前工程：`java-oldstar-server`（Java 8 + Spring Boot 2.1.10 + MyBatis Plus 3.5.0）
> 与 `web-oldstar-vue`（Vue 2.6.10 + Element UI 2.13.2，Options API）。

---

## 一、源功能概览（app-voyage）

- **树形目录**：文件夹 + Markdown 文档，无限层级，单表存储，按工号（emp_no）完全隔离
- **Markdown 编辑/预览**：md-editor-v3 分屏编辑
- **双链 `[[title]]`**：内容渲染时替换为可点击链接，点击按标题查询跳转，未找到提示新建
- **拖拽排序**：el-tree 拖拽，支持同级排序与移入文件夹，移动后 `reorderSiblings()` 归一化（0,10,20…间隔法）
- **导入/导出**：导入 `.md` 文件创建文档；导出文档为 Markdown 下载
- **可拖拽分隔线**：左侧目录树 200~600px，持久化 localStorage
- **搜索过滤、面包屑导航、右键菜单**
- **公开/收藏体系**（wiki升级共享.md）：`is_public` 字段、`wiki_favorites` 收藏表、公开广场（作者聚合树/平铺流）、我的收藏（含失效检测 `is_valid`）

## 二、核心接口（源项目 13 个端点，全部保留）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/wiki/tree` | 个人完整目录树 |
| GET | `/api/wiki/tree/personal` | 个人树 + 收藏夹列表（含 is_valid/is_accessible） |
| GET | `/api/wiki/tree/public?view_type=author_tree\|flat_list` | 公开广场 |
| GET | `/api/wiki/{id}` | 本人文档详情 |
| GET | `/api/wiki/{id}/public` | 详情（允许访问公开文档，收藏/广场用） |
| GET | `/api/wiki/by-title?title=` | 双链跳转 |
| GET | `/api/wiki/{folderId}/children` | 文件夹直接子节点 |
| POST | `/api/wiki/save` | 创建/更新文档 |
| DELETE | `/api/wiki/{id}` | 级联删除 |
| PUT | `/api/wiki/{id}/move` | 移动节点（防循环引用） |
| PUT | `/api/wiki/sort-batch` | 批量排序 |
| PUT | `/api/wiki/{id}/visibility` | 切换公开状态（仅作者） |
| POST / DELETE | `/api/wiki/{id}/favorite` | 收藏 / 取消收藏 |

## 三、本工程改造要点（差异适配）

### 3.1 后端（java-oldstar-server）

| 源项目 | 本工程适配 |
|--------|-----------|
| Java 21 语法（record、text block `"""`、`.toList()`、switch 表达式） | **Java 8**：`WikiNodeVO` 用普通 class + getter/setter；SQL 用字符串拼接；`.collect(Collectors.toList())`；if/else |
| `EmpContext` ThreadLocal | Header `token` 携带 7 位工号，Controller 统一 `@RequestHeader("token")` + `EmpNoUtil.resolveEmpNo()` 校验，非法返回 `ResultBean.error(权限异常)` |
| `Result{code:200}` | `ResultBean{code:0, msg, data}`（对齐 allstar_backend） |
| `BusinessException` + 全局处理器 | 不引入新异常类，Controller 层校验直接返回 `ResultBean.error(ErrorEnum.xxx, tip)`；Service 层用自定义轻量 `WikiBizException`（RuntimeException），由 GlobalExceptionHandler 兜底转 `ResultBean.error(记录不存在/操作失败, msg)` |
| Flyway | SQL 落 `sql/2026-12-02_wiki.sql`，手工执行 |
| 作者名联查 `voyage_user` | 联查本工程 `sys_user`（`emp_no → empNo7`、`user_name → username`），`COALESCE(username, emp_no)` 兜底 |
| `wiki_favorites.document_title` 冗余 | 保留（文档删除后收藏夹仍可显示标题） |

### 3.2 前端（web-oldstar-vue）

| 源项目 | 本工程适配 |
|--------|-----------|
| Vue 3 `<script setup>` / ref / computed | **Vue 2.6 Options API**：data()/computed/watch/mounted |
| Element Plus | **Element UI 2.13.2**：el-tree（draggable/allow-drop/node-drop 均支持）、el-dialog、el-dropdown、el-input 等 |
| md-editor-v3（仅支持 Vue 3） | **不引入**，改用「textarea 编辑 + 内置轻量 Markdown 渲染器预览」双 Tab 分栏，零新增依赖，保证内网可用；后续如需可替换为支持 Vue2 的 `v-md-editor` |
| axios 拦截器 code===200 成功 | 复用本工程 `utils/request.js`（code===0 成功，token header 注入工号） |
| `types/wiki.ts` | 删除，字段注释写在 `api/wiki.js` |
| 404 放行处理双链未找到 | request.js 已统一 Message 提示；双链点击 catch 后走"新建文档"确认弹窗 |

### 3.3 数据库（sql/2026-12-02_wiki.sql）

```sql
wiki_document(id VARCHAR(32) PK 雪花ID, title, content LONGTEXT, type 1文件夹/2文档,
              parent_id DEFAULT '0', sort_order, emp_no, is_public, created_at, updated_at)
wiki_favorites(id BIGINT AUTO, emp_no, document_id, document_title, created_at, UK(emp_no, document_id))
```

与源项目差异：字段名 `create_time/update_time` → `created_at/updated_at`（本工程规范），`emp_no` 为 7 位工号；标题唯一性改为**按人唯一**（应用层校验，源库 uk_title 全局唯一在多人场景会误伤）。

## 四、落位路径（含迁移到 allstar_frontend 时的位置）

```
java-oldstar-server/src/main/java/com/oldstar/
├── controller/WikiController.java        → allstar: 同路径
├── service/WikiDocumentService.java + impl/WikiDocumentServiceImpl.java
├── service/WikiFavoriteService.java  + impl/WikiFavoriteServiceImpl.java
├── entity/WikiDocument.java, WikiFavorite.java
├── mapper/WikiDocumentMapper.java, WikiFavoriteMapper.java
└── model/WikiNodeVO.java, FavoriteItemVO.java, PersonalTreeVO.java, MoveNodeDTO.java, SortOrderDTO.java

web-oldstar-vue/src/
├── api/wiki.js                           → allstar: 同路径
├── utils/markdown.js                     → 轻量 md 渲染器（如目标工程有现成渲染器可替换）
└── views/wiki/
    ├── index.vue                         → 主页面（allstar: views/wiki/index.vue）
    └── component/FolderDocList.vue       → 文件夹卡片列表（allstar: views/wiki/component/）

web-oldstar-vue/src/router/index.js       → 增量: /wiki 路由
sql/2026-12-02_wiki.sql                   → 建表脚本
```

## 五、页面布局

```
┌──────────────────┬──────────────────────────────────┐
│ 视图Tab: 个人/广场 │ 面包屑: 工作区 / 文件夹 / 文档      │
│ [导入][搜索框]     │ ──────────────────────────────── │
│ el-tree 目录树     │ 文件夹视图: FolderDocList 卡片     │
│  📁 📄 …          │ 文档预览: 标题 + 渲染HTML（双链可点）│
│  ⭐ 我的收藏(虚拟)  │ 编辑模式: 标题input + textarea预览 │
│ [新建][编辑]       │   （编辑/预览 双 Tab 分栏）        │
├─可拖拽分隔线───────┴──────────────────────────────────┤
```

## 六、验证清单

- [ ] 新建根文件夹/子文档 → 树刷新
- [ ] 编辑 Markdown 保存 → 预览渲染正确
- [ ] `[[另一文档]]` 点击跳转；不存在 → 提示新建
- [ ] 拖拽移动到其他文件夹 → parentId/sortOrder 正确，防循环
- [ ] 导入 .md / 导出 .md
- [ ] 切换公开 → 公开广场（作者树/平铺）可见，他人可收藏
- [ ] 我的收藏：失效文档置灰 + 移除收藏
- [ ] 分隔线拖拽宽度持久化；搜索过滤树
