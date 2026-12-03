# Wiki 功能迁移清单（→ allstar_frontend）

> 详细改造方案见 [wiki功能重构.md](wiki功能重构.md)。

## 一、文件清单

### SQL
| 本工程文件 | 目标工程操作 |
|-----------|------------|
| `sql/2026-12-02_wiki.sql` | 在目标库执行，建 `wiki_document`、`wiki_favorites` 两表 |

### 后端（改包名 `com.oldstar` → 目标包，直接复制）
| 本工程文件 | 目标落位 |
|-----------|---------|
| `controller/WikiController.java` | `controller/` |
| `service/WikiDocumentService.java` + `impl/WikiDocumentServiceImpl.java` | `service/` |
| `service/WikiFavoriteService.java` + `impl/WikiFavoriteServiceImpl.java` | `service/` |
| `entity/WikiDocument.java`、`entity/WikiFavorite.java` | `entity/` |
| `mapper/WikiDocumentMapper.java`、`mapper/WikiFavoriteMapper.java` | `mapper/` |
| `model/WikiNodeVO.java`、`FavoriteItemVO.java`、`PersonalTreeVO.java`、`MoveNodeDTO.java`、`SortOrderDTO.java` | `model/` |
| `bean/WikiBizException.java` | `bean/`（或复用目标工程已有业务异常） |

### 前端（直接复制）
| 本工程文件 | 目标落位 |
|-----------|---------|
| `src/api/wiki.js` | `src/api/wiki.js` |
| `src/utils/markdown.js` | `src/utils/markdown.js`（若目标工程有现成 md 渲染器可替换） |
| `src/views/wiki/index.vue` | `src/views/wiki/index.vue` |
| `src/views/wiki/component/FolderDocList.vue` | `src/views/wiki/component/FolderDocList.vue` |

### 增量修改（目标工程）
| 文件 | 修改内容 |
|------|---------|
| `src/router/index.js` | constantRoutes 中 `/`（Layout）的 children 增加 `wiki` 子路由（见本工程 `router/index.js:24-29`） |
| `src/utils/request.js` | 响应拦截器需兼容 `code === 0` 视为成功（本工程 `request.js` 已对齐目标工程约定） |
| 全局异常处理器 | 兜底捕获 `WikiBizException`（见本工程 `GlobalExceptionHandler.java:58`） |

## 二、迁移步骤

1. **建表**：目标库执行 `sql/2026-12-02_wiki.sql`。
2. **复制后端**：上表后端文件复制并改包名；确认目标工程有统一响应/异常处理（本工程约定 `ResultBean` code=0 成功）。
3. **复制前端**：上表前端文件原样复制（本工程与目标工程同栈：Vue 2.6.10 Options API + Element UI 2.13.2，无需改写）。
4. **增量配置**：`router/index.js` 注册路由；`request.js` 拦截器兼容 `code === 0`；异常处理器加 `WikiBizException` 兜底。
5. **验证**：新建文件夹/文档 → 编辑保存 → 编辑/预览分栏滚动绑定 → `[[双链]]` 跳转 → 拖拽排序 → 导入导出 → 公开广场（作者树/平铺流）收藏 → 收藏后切换个人/公开视图检查三点菜单完整性。

## 三、迁移注意事项（踩坑记录）

以下机制在重构迭代中逐一验证过，迁移时**必须原样保留**，否则行为会退化：

1. **禁止使用 `el-empty`**：Element UI 2.13.2 无此组件（2.15.0+ 才有）。页面空态已用自定义 `.empty-state`（`index.vue`）与 `.fdl-empty`（`FolderDocList.vue`）结构替代。
2. **树节点下拉菜单必须带 `:key`**：三棵树（个人树 `'p'+id`、作者树 `'a'+id`、平铺流 `'f'+id`）的 `el-dropdown` 均绑定 `:key="前缀 + id + '-' + treeVersion"`，且 `treeVersion` 在 `loadTree()` 的 `finally` 中递增。否则在公开广场收藏后切回个人视图时，`el-dropdown-menu` 浮层 DOM 复用会残留旧菜单（三点下拉只剩"收藏"一项）。
3. **编辑器为原生 `<textarea>`**：编辑区不能改回 `el-input` + `@scroll.native`——`scroll` 事件不冒泡，`.native` 只绑到组件根 div，编辑→预览方向的滚动同步会失效。滚动同步采用 rAF 锁定机制（`_activeSide` / `_lastWritten` / `_prevSrcTop`，见 `index.vue` 的 `syncScroll`）。
4. **页面高度**：本工程布局无 StatusBar 底栏，`index.vue` 根容器为 `height: 100vh` 贴底；迁移到目标工程时按其 Layout 实际结构调整（若目标有底栏需扣除其高度）。
5. **树节点数量标签与快捷操作**：文件夹/作者节点的数量 `<el-tag>` 位于 `.tree-node-label` 内、紧贴名称靠左（不要作为 `space-between` 布局的独立子项，否则会被推向行中间）；平铺流的 ⋮ 快捷操作依赖 `.flat-item:hover .tree-node-actions { visibility: visible }` 悬停显示（缺该规则则操作入口丢失）。
