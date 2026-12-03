# Wiki 功能迁移指南（→ allstar_backend / allstar_frontend）

> 目标工程后端包名为 `com.bocfintech.allstar`，本工程为 `com.oldstar`，**复制后端文件后需统一替换包名**。

## 一、迁移步骤

### 1. 建表
在目标库执行 `sql/2026-12-02_wiki.sql`。

### 2. 复制后端（→ allstar_backend）
| 本工程文件 | 目标落位（包 `com.bocfintech.allstar`） |
|-----------|---------|
| `controller/WikiController.java` | `controller` |
| `service/WikiDocumentService.java` + `impl/WikiDocumentServiceImpl.java` | `service` |
| `service/WikiFavoriteService.java` + `impl/WikiFavoriteServiceImpl.java` | `service` |
| `entity/WikiDocument.java`、`WikiFavorite.java` | `entity` |
| `mapper/WikiDocumentMapper.java`、`WikiFavoriteMapper.java` | `mapper` |
| `model/WikiNodeVO.java`、`FavoriteItemVO.java`、`PersonalTreeVO.java`、`MoveNodeDTO.java`、`SortOrderDTO.java` | `model` |
| `bean/WikiBizException.java` | `bean`（或复用目标工程已有业务异常） |

复制后操作：
- 全局替换 `com.oldstar` → `com.bocfintech.allstar`。
- 全局异常处理器兜底捕获 `WikiBizException`（参考本工程 `GlobalExceptionHandler.java`）。
- 确认目标工程统一响应兼容 `ResultBean`（code=0 成功）。

### 3. 复制前端（→ allstar_frontend，同栈 Vue 2.6 + Element UI，原样复制）
| 本工程文件 | 目标落位 |
|-----------|---------|
| `src/api/wiki.js` | `src/api/wiki.js` |
| `src/utils/markdown.js` | `src/utils/markdown.js`（若目标有现成 md 渲染器可替换） |
| `src/views/wiki/index.vue` | `src/views/wiki/index.vue` |
| `src/views/wiki/component/FolderDocList.vue` | `src/views/wiki/component/FolderDocList.vue` |

增量修改：
- `src/router/index.js`：constantRoutes 中 `/`（Layout）的 children 增加 `wiki` 子路由（参考本工程 `router/index.js`）。
- `src/utils/request.js`：响应拦截器兼容 `code === 0` 视为成功。

### 4. 验证
新建文件夹/文档 → 编辑保存 → 分栏滚动同步 → `[[双链]]` 跳转 → 拖拽排序 → 导入导出 → 公开广场收藏 → 收藏后切回个人视图检查三点菜单完整性。

## 二、必须保留的实现细节（踩坑记录）

1. **禁用 `el-empty`**：Element UI 2.13.2 无此组件，空态用自定义 `.empty-state` / `.fdl-empty` 结构。
2. **树节点下拉菜单绑定 `:key="前缀+id+'-'+treeVersion"`**，且 `treeVersion` 在 `loadTree()` 的 `finally` 中递增；否则收藏后切回个人视图时下拉菜单会残留旧项。
3. **编辑器必须是原生 `<textarea>`**：`el-input` 的 `.native` scroll 绑定不生效，会导致编辑→预览方向滚动同步失效（同步机制见 `index.vue` 的 `syncScroll`，rAF 锁定）。
4. **页面高度**：本工程根容器 `height: 100vh` 贴底；若目标工程 Layout 有底栏需相应扣除。
5. **数量标签位置**：文件夹/作者节点的 `<el-tag>` 需在 `.tree-node-label` 内紧贴名称靠左；平铺流 ⋮ 操作依赖 `.flat-item:hover .tree-node-actions { visibility: visible }` 悬停显示。
