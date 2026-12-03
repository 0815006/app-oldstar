<template>
  <div class="wiki-manager" :class="{ 'is-resizing': isResizing }">
    <!-- ========== 左侧边栏：目录树 ========== -->
    <aside class="wiki-sidebar" :style="{ width: sidebarWidth + 'px', minWidth: sidebarWidth + 'px' }">
      <!-- 顶部工具栏：标题 + 导入 + 视图切换 -->
      <div class="sb-header">
        <span class="sb-title">📑 Wiki文档</span>
        <div class="sb-header-actions">
          <el-button v-if="viewMode === 'personal'" size="mini" type="primary" plain @click="onImportClick">
            导入
          </el-button>
          <input ref="fileInput" type="file" accept=".md" style="display:none" @change="handleMdFileChange">
          <el-switch
            v-model="viewMode"
            active-value="public"
            inactive-value="personal"
            active-text="公开"
            inactive-text="个人"
            @change="handleViewChange"
          />
        </div>
      </div>

      <!-- 搜索栏 + 刷新 -->
      <div class="sb-search">
        <el-input v-model="filterText" size="small" placeholder="搜索文档或文件夹..." prefix-icon="el-icon-search" clearable />
        <el-button size="small" icon="el-icon-refresh" circle @click="refreshTree" />
      </div>

      <!-- 公开广场子视图切换 -->
      <div v-if="viewMode === 'public'" class="sb-public-switch">
        <el-radio-group v-model="publicViewType" size="mini" @change="refreshTree">
          <el-radio-button label="author_tree">作者树</el-radio-button>
          <el-radio-button label="flat_list">平铺流</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 目录树区域 -->
      <div class="sb-tree">
        <div v-if="viewMode === 'personal' && treeDisplayData.length === 0" class="empty-state">
          <i class="el-icon-document-copy" />
          <p>暂无文档，请新建或导入</p>
        </div>

        <!-- 个人视图：可拖拽树 -->
        <el-tree
          v-else-if="viewMode === 'personal'"
          ref="tree"
          v-loading="treeLoading"
          :data="treeDisplayData"
          :props="treeProps"
          node-key="id"
          default-expand-all
          highlight-current
          :expand-on-click-node="false"
          :filter-node-method="filterNode"
          :allow-drop="allowDrop"
          :allow-drag="allowDrag"
          draggable
          @node-click="handleNodeClick"
          @node-drop="handleNodeDrop"
        >
          <span slot-scope="{ data }" class="tree-node" :class="{ 'is-invalid': isFavInvalid(data) }">
            <span class="tree-node-label">
              <i :class="data.type === 1 ? 'el-icon-folder text-amber' : 'el-icon-document text-indigo'" />
              {{ nodeTitle(data) }}
              <el-tag v-if="data.type === 1 && data.children && data.children.length" size="mini" type="info" class="node-tag">
                {{ data.children.length }}
              </el-tag>
            </span>
            <el-tag v-if="isFavInvalid(data)" size="mini" type="danger" class="node-tag">⚠️ 已删除</el-tag>
            <el-tag v-else-if="data.isPublic === 1 && data.type === 2" size="mini" type="success" class="node-tag">公开</el-tag>
            <span class="tree-node-actions" @click.stop>
              <!-- 上移/下移快捷按钮（仅个人文档树节点，排除收藏条目与虚拟收藏夹根节点） -->
              <el-button
                v-if="!isFavNode(data) && !isVirtualFavoritesNode(data)"
                v-show="hasSiblingsAbove(data)"
                type="text"
                size="small"
                class="node-sort-btn"
                icon="el-icon-caret-top"
                title="上移"
                @click.stop="handleMoveUp(data)"
              />
              <el-button
                v-if="!isFavNode(data) && !isVirtualFavoritesNode(data)"
                v-show="hasSiblingsBelow(data)"
                type="text"
                size="small"
                class="node-sort-btn"
                icon="el-icon-caret-bottom"
                title="下移"
                @click.stop="handleMoveDown(data)"
              />
              <el-dropdown :key="'p' + data.id + '-' + treeVersion" trigger="click" @command="cmd => handleNodeCommand(cmd, data)">
                <i class="el-icon-more tree-node-more" />
                <el-dropdown-menu slot="dropdown">
                  <!-- 虚拟收藏夹根节点 -->
                  <template v-if="data.id === 'virtual_favorites'">
                    <el-dropdown-item command="clearFavorites" icon="el-icon-delete">清空收藏夹</el-dropdown-item>
                  </template>
                  <!-- 收藏条目 -->
                  <template v-else-if="isFavNode(data)">
                    <el-dropdown-item v-if="isFavInvalid(data)" command="removeFavorite" icon="el-icon-delete">移除收藏</el-dropdown-item>
                    <el-dropdown-item v-else command="removeFavorite" icon="el-icon-star-off">取消收藏</el-dropdown-item>
                  </template>
                  <!-- 个人文档树 -->
                  <template v-else>
                    <el-dropdown-item v-if="data.type === 1" command="createDoc" icon="el-icon-document-add">新建文档</el-dropdown-item>
                    <el-dropdown-item v-if="data.type === 1" command="createFolder" icon="el-icon-folder-add">新建文件夹</el-dropdown-item>
                    <el-dropdown-item v-if="data.type === 1" command="importMd" icon="el-icon-upload2">导入 .md 到此</el-dropdown-item>
                    <el-dropdown-item command="rename" icon="el-icon-edit">重命名</el-dropdown-item>
                    <el-dropdown-item v-if="data.type === 2" command="export" icon="el-icon-download">导出 Markdown</el-dropdown-item>
                    <el-dropdown-item v-if="data.type === 2 && data.userId === currentEmpNo" command="visibility" icon="el-icon-share">
                      {{ data.isPublic === 1 ? '设为私密' : '公开至广场' }}
                    </el-dropdown-item>
                    <el-dropdown-item command="delete" icon="el-icon-delete" class="danger-item">删除</el-dropdown-item>
                  </template>
                </el-dropdown-menu>
              </el-dropdown>
            </span>
          </span>
        </el-tree>

        <!-- 公开视图：作者树 -->
        <el-tree
          v-else-if="publicViewType === 'author_tree'"
          ref="publicTree"
          v-loading="treeLoading"
          :data="treeData"
          :props="treeProps"
          node-key="id"
          default-expand-all
          highlight-current
          :expand-on-click-node="false"
          :filter-node-method="filterNode"
          @node-click="handlePublicNodeClick"
        >
          <span slot-scope="{ data }" class="tree-node">
            <span class="tree-node-label">
              <i :class="data.type === 1 ? 'el-icon-folder text-amber' : 'el-icon-document text-indigo'" />
              {{ data.title }}
              <el-tag v-if="data.type === 1 && data.children && data.children.length" size="mini" type="info" class="node-tag">
                {{ data.children.length }}
              </el-tag>
            </span>
            <el-tag v-if="data.isFavorited" size="mini" type="warning" class="node-tag">✓ 已收藏</el-tag>
            <span class="tree-node-actions" @click.stop>
              <el-dropdown :key="'a' + data.id + '-' + treeVersion" trigger="click" @command="cmd => handlePublicCommand(cmd, data)">
                <i class="el-icon-more tree-node-more" />
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item v-if="data.type === 2 && !data.isFavorited" command="favorite" icon="el-icon-star-on">收藏</el-dropdown-item>
                  <el-dropdown-item v-if="data.type === 2 && data.isFavorited" command="unfavorite" icon="el-icon-star-off">取消收藏</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </span>
          </span>
        </el-tree>

        <!-- 公开视图：平铺流 -->
        <div v-else class="flat-list">
          <div v-if="publicFlatList.length === 0" class="empty-state">
            <i class="el-icon-document-copy" />
            <p>暂无公开文档</p>
          </div>
          <div v-for="item in publicFlatList" :key="item.id" class="flat-item" @click="handlePublicNodeClick(item)">
            <span class="flat-item-label">
              <i :class="item.type === 1 ? 'el-icon-folder text-amber' : 'el-icon-document text-indigo'" />
              {{ item.title }}
            </span>
            <el-tag v-if="item.isFavorited" size="mini" type="warning">✓ 已收藏</el-tag>
            <span class="flat-item-meta">{{ item.authorName }} · {{ formatTime(item.updateTime) }}</span>
            <span class="tree-node-actions" @click.stop>
              <el-dropdown :key="'f' + item.id + '-' + treeVersion" trigger="click" @command="cmd => handlePublicCommand(cmd, item)">
                <i class="el-icon-more tree-node-more" />
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item v-if="item.type === 2 && !item.isFavorited" command="favorite" icon="el-icon-star-on">收藏</el-dropdown-item>
                  <el-dropdown-item v-if="item.type === 2 && item.isFavorited" command="unfavorite" icon="el-icon-star-off">取消收藏</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </span>
          </div>
        </div>
      </div>

      <!-- 底部操作栏（仅个人视图） -->
      <div v-if="viewMode === 'personal'" class="sb-footer">
        <el-button size="small" class="footer-btn" icon="el-icon-document-add" @click="openCreateDialog('createDoc', null, '0')">根文档</el-button>
        <el-button size="small" class="footer-btn" icon="el-icon-folder-add" @click="openCreateDialog('createFolder', null, '0')">根文件夹</el-button>
        <el-button
          v-if="currentDoc.id && isMyDoc"
          size="small"
          type="primary"
          class="footer-btn footer-btn-full"
          icon="el-icon-edit"
          @click="toggleEditMode"
        >
          {{ isEditing ? '保存修改' : '编辑当前文档' }}
        </el-button>
      </div>
    </aside>

    <!-- ========== 可拖拽分隔线 ========== -->
    <div class="wiki-resizer" @mousedown="startResize"><div class="resizer-line" /></div>

    <!-- ========== 右侧内容区 ========== -->
    <main v-loading="contentLoading" class="wiki-content">
      <!-- 顶部面包屑 -->
      <header class="content-header">
        <div class="breadcrumb">
          <span class="crumb-root" @click="navigateToRoot">工作区</span>
          <span v-for="(crumb, idx) in breadcrumbPath" :key="crumb.id" class="crumb-item">
            <span class="crumb-sep">/</span>
            <span
              class="crumb"
              :class="{ 'is-last': idx === breadcrumbPath.length - 1 }"
              @click="jumpToBreadcrumb(crumb)"
            >{{ crumb.title }}</span>
          </span>
        </div>
        <span v-if="lastUpdateTimeDisplay" class="update-time">最后更新：{{ lastUpdateTimeDisplay }}</span>
      </header>

      <!-- 内容区域 -->
      <div class="content-body" :class="{ 'is-editing': isEditing && editDoc.id }" @click="handleContentClick">
        <!-- 编辑模式：工具栏 + 左右分栏 + 滚动同步 -->
        <div v-if="isEditing && editDoc.id" class="doc-edit">
          <el-input v-model="editDoc.title" placeholder="无标题文档" class="doc-edit-title" />

          <!-- Markdown 工具栏 -->
          <div class="edit-toolbar">
            <button type="button" class="tb-btn" title="一级标题" @click="insertLinePrefix('# ')"><b>H1</b></button>
            <button type="button" class="tb-btn" title="二级标题" @click="insertLinePrefix('## ')"><b>H2</b></button>
            <button type="button" class="tb-btn" title="三级标题" @click="insertLinePrefix('### ')"><b>H3</b></button>
            <span class="tb-sep" />
            <button type="button" class="tb-btn tb-bold" title="加粗" @click="insertWrap('**', '**', '加粗文字')">B</button>
            <button type="button" class="tb-btn tb-italic" title="斜体" @click="insertWrap('*', '*', '斜体文字')">I</button>
            <button type="button" class="tb-btn tb-strike" title="删除线" @click="insertWrap('~~', '~~', '删除文字')">S</button>
            <span class="tb-sep" />
            <button type="button" class="tb-btn" title="引用" @click="insertLinePrefix('> ')">❝</button>
            <button type="button" class="tb-btn" title="无序列表" @click="insertLinePrefix('- ')">•≡</button>
            <button type="button" class="tb-btn" title="有序列表" @click="insertLinePrefix('1. ')">1≡</button>
            <span class="tb-sep" />
            <button type="button" class="tb-btn" title="行内代码" @click="insertWrap('`', '`', 'code')">‹/›</button>
            <button type="button" class="tb-btn" title="代码块" @click="insertCodeBlock()">```</button>
            <span class="tb-sep" />
            <button type="button" class="tb-btn" title="链接" @click="insertWrap('[', '](https://)', '链接文字')">🔗</button>
            <button type="button" class="tb-btn" title="图片" @click="insertWrap('![', '](https://)', '图片描述')">🖼</button>
            <span class="tb-sep" />
            <button type="button" class="tb-btn" title="表格" @click="insertTable()">▦</button>
            <button type="button" class="tb-btn" title="分割线" @click="insertBlock('---')">—</button>
            <span class="tb-flex" />
            <span class="tb-count">{{ (editDoc.content || '').length }} 字</span>
          </div>

          <!-- 左右分栏：编辑 / 预览，上下滚动绑定同步 -->
          <div class="edit-panels">
            <!-- 原生 textarea：scroll 事件不冒泡，须直接绑定才能同步到预览 -->
            <textarea
              ref="editTextarea"
              v-model="editDoc.content"
              class="edit-panel-editor"
              placeholder="支持 Markdown 语法，使用 [[文档标题]] 创建双链"
              spellcheck="false"
              @scroll="handleEditScroll"
            />
            <div ref="editPreview" class="edit-panel-preview rendered-md" v-html="editPreviewHtml" @scroll="handlePreviewScroll" />
          </div>
        </div>

        <!-- 文件夹内容预览 -->
        <folder-doc-list
          v-else-if="currentFolder && !currentDoc.id"
          :folder-title="currentFolder.title"
          :children="folderChildren"
          :loading="contentLoading"
          @select-node="handleFolderChildClick"
          @create-doc="openCreateDialog('createDoc', null, currentFolder.id)"
          @import-markdown="triggerImport(currentFolder.id)"
        />

        <!-- 文档预览 -->
        <div v-else-if="currentDoc.id" class="doc-view">
          <h1 class="doc-view-title">{{ currentDoc.title }}</h1>
          <div class="doc-preview rendered-md" v-html="previewHtml" />
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-state empty-lg">
          <i class="el-icon-reading" />
          <p>请在左侧选择或导入一个 Wiki 文档开始阅读</p>
        </div>
      </div>
    </main>

    <!-- ========== 新建/重命名对话框 ========== -->
    <el-dialog :visible.sync="dialogVisible" :title="dialogTitle" width="420px" :close-on-click-modal="false">
      <el-form @submit.native.prevent="handleDialogConfirm">
        <el-form-item label="名称" required>
          <el-input v-model="dialogFormTitle" placeholder="请输入名称" maxlength="100" show-word-limit @keyup.enter.native="handleDialogConfirm" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!dialogFormTitle.trim()" @click="handleDialogConfirm">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  getPersonalTree, getPublicTree, getDocDetail, getDocDetailPublic,
  getDocByTitle, saveDoc, deleteDoc, moveNode, updateVisibility,
  addFavorite, removeFavorite, getFolderChildren
} from '@/api/wiki'
import { renderMarkdown } from '@/utils/markdown'
import { getCurrentEmpNo } from '@/utils/currentUser'
import FolderDocList from './component/FolderDocList'

const SIDEBAR_WIDTH_KEY = 'oldstar_wiki_sidebar_width'

export default {
  name: 'WikiManager',
  components: { FolderDocList },
  data() {
    return {
      viewMode: 'personal',            // personal | public
      publicViewType: 'flat_list',     // author_tree | flat_list（默认平铺流，对齐原系统）
      treeData: [],
      favorites: [],
      treeLoading: false,
      treeVersion: 0,                   // 每次树刷新递增，强制重建 dropdown 菜单浮层
      currentDoc: { id: '', title: '', content: '', type: 2, parentId: '0', isPublic: 0 },
      currentFolder: null,
      folderChildren: [],
      contentLoading: false,
      isEditing: false,
      editDoc: { id: '', title: '', content: '', type: 2, parentId: '0', isPublic: 0 },
      filterText: '',
      sidebarWidth: 320,
      isResizing: false,
      // 新建/重命名对话框
      dialogVisible: false,
      dialogMode: 'createDoc',         // createDoc | createFolder | rename
      dialogFormTitle: '',
      dialogTargetData: null,
      dialogParentId: '0',
      importTargetFolderId: null
    }
  },
  computed: {
    treeProps() {
      return { children: 'children', label: 'title' }
    },
    /** 当前操作工号（三点菜单"公开至广场/设为私密"仅作者本人可见） */
    currentEmpNo() {
      return getCurrentEmpNo()
    },
    /** 新建/重命名对话框标题 */
    dialogTitle() {
      if (this.dialogMode === 'createDoc') return '新建文档'
      if (this.dialogMode === 'createFolder') return '新建文件夹'
      return '重命名'
    },
    /** 当前文档是否归属于本人（收藏的他人文档不允许编辑） */
    isMyDoc() {
      const doc = this.currentDoc
      if (!doc || !doc.id || doc.type !== 2) return false
      return String(doc.empNo || '') === getCurrentEmpNo()
    },
    /** 树展示数据：个人视图追加虚拟收藏夹节点 */
    treeDisplayData() {
      if (this.viewMode !== 'personal') return this.treeData
      return [
        ...this.treeData,
        {
          id: 'virtual_favorites',
          title: '⭐ 我的收藏',
          type: 1,
          parentId: '0',
          children: this.favorites.map(fav => ({
            id: 'fav_' + fav.id,
            title: (fav.documentTitle || '(无标题)') +
              (fav.isValid === false ? ' ⚠️ 源文档已被作者删除' : (fav.isAccessible === false ? ' 🔒 文档已设为私密' : '')),
            type: 2,
            parentId: 'virtual_favorites',
            isPublic: 0,
            userId: fav.authorId,
            authorName: fav.authorName,
            isValid: fav.isValid,
            documentId: fav.documentId,
            _favRecord: fav
          }))
        }
      ]
    },
    publicFlatList() {
      if (this.viewMode !== 'public' || this.publicViewType !== 'flat_list') return []
      return this.treeData || []
    },
    previewHtml() {
      return renderMarkdown(this.currentDoc.content)
    },
    editPreviewHtml() {
      return renderMarkdown(this.editDoc.content)
    },
    lastUpdateTimeDisplay() {
      const t = this.currentDoc.updatedAt || this.currentDoc.updateTime
      return t ? this.formatTime(t) : ''
    },
    breadcrumbPath() {
      const targetId = this.currentDoc.id || (this.currentFolder && this.currentFolder.id)
      if (!targetId) return []
      const path = []
      const find = (nodes, parents) => {
        for (const node of nodes) {
          if (node.id === targetId) {
            path.push(...parents, { id: node.id, title: node.title })
            return true
          }
          if (node.children && find(node.children, parents.concat({ id: node.id, title: node.title }))) {
            return true
          }
        }
        return false
      }
      find(this.treeDisplayData, [])
      return path
    }
  },
  watch: {
    filterText(val) {
      this.$refs.tree && this.$refs.tree.filter(val)
      this.$refs.publicTree && this.$refs.publicTree.filter(val)
    }
  },
  mounted() {
    const saved = localStorage.getItem(SIDEBAR_WIDTH_KEY)
    const parsed = saved ? parseInt(saved, 10) : NaN
    if (!isNaN(parsed) && parsed >= 200 && parsed <= 600) this.sidebarWidth = parsed
    this.loadTree()
  },
  methods: {
    formatTime(t) {
      if (!t) return ''
      const d = new Date(t)
      if (isNaN(d.getTime())) return String(t)
      const pad = n => (n < 10 ? '0' + n : n)
      return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()) +
        ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes())
    },

    // ========== 数据加载 ==========
    loadTree() {
      this.treeLoading = true
      const promise = this.viewMode === 'personal'
        ? getPersonalTree().then(res => {
          this.treeData = res.data.tree || []
          this.favorites = res.data.favorites || []
        })
        : getPublicTree(this.publicViewType).then(res => {
          this.treeData = res.data || []
          this.favorites = []
        })
      promise
        .catch(() => {})
        .finally(() => { this.treeLoading = false; this.treeVersion++ })
    },
    refreshTree() {
      this.loadTree()
    },
    handleViewChange() {
      this.currentDoc = { id: '', title: '', content: '', type: 2, parentId: '0', isPublic: 0 }
      this.currentFolder = null
      this.isEditing = false
      this.loadTree()
    },

    // ========== 树节点辅助 ==========
    nodeTitle(data) {
      if (data._favRecord && data._favRecord.isValid === false) {
        return data.title
      }
      return data.title
    },
    isFavNode(data) {
      return !!(data.id && String(data.id).indexOf('fav_') === 0)
    },
    isFavInvalid(data) {
      return !!(data._favRecord && data._favRecord.isValid === false)
    },
    isVirtualFavoritesNode(data) {
      return data.id === 'virtual_favorites'
    },
    filterNode(value, data) {
      if (!value) return true
      return (data.title || '').toLowerCase().indexOf(value.toLowerCase()) !== -1
    },

    // ========== 拖拽 ==========
    allowDrop(draggingNode, dropNode, type) {
      if (type === 'inner') return dropNode.data.type === 1
      return true
    },
    allowDrag(draggingNode) {
      return this.viewMode === 'personal' && !this.isFavNode(draggingNode.data) && !this.isVirtualFavoritesNode(draggingNode.data)
    },
    handleNodeDrop(draggingNode, dropNode, dropType) {
      const dragData = draggingNode.data
      let newParentId
      let newSortOrder = 0
      if (dropType === 'inner') {
        newParentId = dropNode.data.id
      } else {
        newParentId = dropNode.data.parentId || '0'
        newSortOrder = (dropNode.data.sortOrder || 0) + 10
      }
      moveNode(dragData.id, newParentId, newSortOrder)
        .then(() => this.loadTree())
        .catch(() => {})
    },

    // ========== 树节点上移/下移快捷按钮（对齐参照工程三点菜单旁的排序控制） ==========
    /** 在树展示数据中定位节点父级与同级兄弟列表 */
    findParentNode(data) {
      const rootList = this.treeDisplayData
      if (rootList.some(n => n.id === data.id)) {
        return { parentId: '0', siblings: rootList }
      }
      const find = (nodes) => {
        for (const node of nodes) {
          if (node.children) {
            if (node.children.some(c => c.id === data.id)) {
              return { parentId: node.id, siblings: node.children }
            }
            const found = find(node.children)
            if (found) return found
          }
        }
        return null
      }
      return find(rootList)
    },
    hasSiblingsAbove(data) {
      const parent = this.findParentNode(data)
      if (!parent) return false
      return parent.siblings.findIndex(s => s.id === data.id) > 0
    },
    hasSiblingsBelow(data) {
      const parent = this.findParentNode(data)
      if (!parent) return false
      return parent.siblings.findIndex(s => s.id === data.id) < parent.siblings.length - 1
    },
    handleMoveUp(data) {
      const parent = this.findParentNode(data)
      if (!parent) return
      const idx = parent.siblings.findIndex(s => s.id === data.id)
      if (idx <= 0) return
      moveNode(data.id, parent.parentId, (idx - 1) * 10 - 5)
        .then(() => this.loadTree())
        .catch(() => {})
    },
    handleMoveDown(data) {
      const parent = this.findParentNode(data)
      if (!parent) return
      const idx = parent.siblings.findIndex(s => s.id === data.id)
      if (idx >= parent.siblings.length - 1) return
      moveNode(data.id, parent.parentId, (idx + 1) * 10 + 5)
        .then(() => this.loadTree())
        .catch(() => {})
    },

    // ========== 节点点击 ==========
    handleNodeClick(data) {
      if (this.isVirtualFavoritesNode(data)) return
      // 收藏条目
      if (this.isFavNode(data)) {
        const fav = data._favRecord
        if (!fav.isValid) {
          this.$message.warning('源文档已被作者删除，可在节点右侧菜单中移除收藏')
          return
        }
        if (fav.isAccessible === false) {
          this.$message.warning('该文档已被作者设为私密，无法访问')
          return
        }
        this.openDoc(fav.documentId, true)
        return
      }
      if (data.type === 1) {
        this.isEditing = false
        this.currentDoc = { id: '', title: '', content: '', type: 2, parentId: '0', isPublic: 0 }
        this.currentFolder = data
        this.contentLoading = true
        getFolderChildren(data.id)
          .then(res => { this.folderChildren = res.data || [] })
          .catch(() => { this.folderChildren = data.children || [] })
          .finally(() => { this.contentLoading = false })
      } else {
        this.openDoc(data.id, false)
      }
    },
    handleFolderChildClick(item) {
      this.handleNodeClick(item)
    },
    handlePublicNodeClick(data) {
      if (data.type === 2) {
        this.openDoc(data.id, true)
        // 平铺流补充作者信息
        if (data.authorName) this.$nextTick(() => this.$set(this.currentDoc, 'authorName', data.authorName))
      }
    },
    openDoc(id, usePublic) {
      this.currentFolder = null
      this.isEditing = false
      this.contentLoading = true
      const fetch = usePublic ? getDocDetailPublic(id) : getDocDetail(id)
      fetch
        .then(res => {
          this.currentDoc = res.data || { id: '', title: '', content: '', type: 2, parentId: '0', isPublic: 0 }
        })
        .catch(() => {})
        .finally(() => { this.contentLoading = false })
    },

    // ========== 面包屑 ==========
    navigateToRoot() {
      this.currentDoc = { id: '', title: '', content: '', type: 2, parentId: '0', isPublic: 0 }
      this.currentFolder = null
      this.isEditing = false
    },
    jumpToBreadcrumb(item) {
      const node = this.findNodeById(item.id)
      if (node) this.handleNodeClick(node)
    },
    findNodeById(id, nodes) {
      const list = nodes || this.treeDisplayData
      for (const node of list) {
        if (node.id === id) return node
        if (node.children) {
          const found = this.findNodeById(id, node.children)
          if (found) return found
        }
      }
      return null
    },

    // ========== 新建/重命名对话框 ==========
    openCreateDialog(mode, targetData, parentId) {
      this.dialogMode = mode
      this.dialogTargetData = targetData || null
      this.dialogParentId = parentId || '0'
      this.dialogFormTitle = ''
      this.dialogVisible = true
    },
    handleDialogConfirm() {
      const title = (this.dialogFormTitle || '').trim()
      if (!title) return
      if (this.dialogMode === 'createDoc') {
        saveDoc({ title, content: '', type: 2, parentId: this.dialogParentId, isPublic: 0 })
          .then(() => { this.$message.success('创建成功'); this.dialogVisible = false; this.loadTree() })
          .catch(() => {})
      } else if (this.dialogMode === 'createFolder') {
        saveDoc({ title, content: '', type: 1, parentId: this.dialogParentId, isPublic: 0 })
          .then(() => { this.$message.success('创建成功'); this.dialogVisible = false; this.loadTree() })
          .catch(() => {})
      } else if (this.dialogMode === 'rename' && this.dialogTargetData) {
        const d = this.dialogTargetData
        saveDoc({ id: d.id, title, type: d.type, parentId: d.parentId, isPublic: d.isPublic })
          .then(() => {
            this.$message.success('重命名成功')
            this.dialogVisible = false
            // 同步更新右侧正在查看的文档/文件夹标题
            if (this.currentDoc.id === d.id) this.currentDoc.title = title
            if (this.currentFolder && this.currentFolder.id === d.id) this.currentFolder.title = title
            this.loadTree()
          })
          .catch(() => {})
      }
    },

    // ========== 节点命令 ==========
    handleNodeCommand(cmd, data) {
      switch (cmd) {
        case 'createDoc': this.openCreateDialog('createDoc', null, data.id); break
        case 'createFolder': this.openCreateDialog('createFolder', null, data.id); break
        case 'importMd': this.triggerImport(data.id); break
        case 'rename': this.openCreateDialog('rename', data); break
        case 'export': this.exportNode(data); break
        case 'visibility': this.toggleVisibility(data); break
        case 'delete': this.deleteNode(data); break
        case 'removeFavorite': this.doRemoveFavorite((data._favRecord && data._favRecord.documentId) || data.documentId, !!(data._favRecord && data._favRecord.isValid === false)); break
        case 'clearFavorites': this.clearFavorites(); break
      }
    },
    handlePublicCommand(cmd, data) {
      if (cmd === 'favorite') {
        addFavorite(data.id)
          .then(() => { this.$message.success('收藏成功'); this.loadTree() })
          .catch(() => {})
      } else if (cmd === 'unfavorite') {
        removeFavorite(data.id)
          .then(() => { this.$message.success('已取消收藏'); this.loadTree() })
          .catch(() => {})
      }
    },
    deleteNode(data) {
      this.$confirm(`确定删除「${data.title}」及其所有子节点吗？`, '删除确认', { type: 'warning' })
        .then(() => deleteDoc(data.id))
        .then(() => {
          this.$message.success('删除成功')
          if (this.currentDoc.id === data.id) {
            this.navigateToRoot()
          } else if (this.currentFolder && this.currentFolder.id === data.id) {
            // 删除的是正在浏览的文件夹：清空右侧文件夹视图
            this.currentFolder = null
            this.folderChildren = []
          }
          this.loadTree()
        })
        .catch(() => {})
    },
    toggleVisibility(data) {
      const target = data.isPublic === 1 ? 0 : 1
      updateVisibility(data.id, target)
        .then(() => {
          this.$message.success(target === 1 ? '已公开至广场' : '已设为私密')
          this.loadTree()
          if (this.currentDoc.id === data.id) this.currentDoc.isPublic = target
        })
        .catch(() => {})
    },
    doRemoveFavorite(documentId, isInvalidFav) {
      removeFavorite(documentId)
        .then(() => {
          this.$message.success(isInvalidFav ? '已移除失效收藏' : '已取消收藏')
          this.loadTree()
        })
        .catch(() => {})
    },
    clearFavorites() {
      const ids = this.favorites.map(f => f.documentId)
      if (!ids.length) return
      this.$confirm('确定清空所有收藏吗？', '清空收藏夹', { type: 'warning' })
        .then(() => Promise.all(ids.map(id => removeFavorite(id))))
        .then(() => { this.$message.success('已清空收藏夹'); this.loadTree() })
        .catch(() => {})
    },

    // ========== 编辑工具栏 ==========
    getNativeTextarea() {
      return this.$refs.editTextarea || null
    },
    /** 包裹式插入：在选区两侧加语法（如 **粗体**），保留选区便于覆盖 */
    insertWrap(prefix, suffix, placeholder) {
      const el = this.getNativeTextarea()
      if (!el) return
      const content = this.editDoc.content || ''
      const start = el.selectionStart
      const end = el.selectionEnd
      const body = content.slice(start, end) || placeholder || ''
      this.editDoc.content = content.slice(0, start) + prefix + body + suffix + content.slice(end)
      this.$nextTick(() => {
        el.focus()
        el.setSelectionRange(start + prefix.length, start + prefix.length + body.length)
      })
    },
    /** 行前缀插入/移除：标题、引用、列表（对已全部带前缀的行做 toggle） */
    insertLinePrefix(prefix) {
      const el = this.getNativeTextarea()
      if (!el) return
      const content = this.editDoc.content || ''
      const start = el.selectionStart
      const end = el.selectionEnd
      const lineStart = content.lastIndexOf('\n', start - 1) + 1
      let lineEnd = content.indexOf('\n', end)
      if (lineEnd === -1) lineEnd = content.length
      const lines = content.slice(lineStart, lineEnd).split('\n')
      const allPrefixed = lines.every(line => line.indexOf(prefix) === 0)
      const newBlock = lines
        .map(line => (allPrefixed ? line.slice(prefix.length) : prefix + line))
        .join('\n')
      this.editDoc.content = content.slice(0, lineStart) + newBlock + content.slice(lineEnd)
      this.$nextTick(() => {
        el.focus()
        el.setSelectionRange(lineStart, lineStart + newBlock.length)
      })
    },
    /** 整块插入：代码块、表格、分割线（自动补换行） */
    insertBlock(text) {
      const el = this.getNativeTextarea()
      if (!el) return
      const content = this.editDoc.content || ''
      const start = el.selectionStart
      const lead = start > 0 && content.charAt(start - 1) !== '\n' ? '\n\n' : ''
      const insert = lead + text + '\n'
      this.editDoc.content = content.slice(0, start) + insert + content.slice(start)
      this.$nextTick(() => {
        el.focus()
        const pos = start + insert.length
        el.setSelectionRange(pos, pos)
      })
    },
    insertCodeBlock() {
      this.insertBlock('```\n// 代码\n```')
    },
    insertTable() {
      this.insertBlock('| 列1 | 列2 | 列3 |\n| --- | --- | --- |\n| 内容 | 内容 | 内容 |')
    },

    // ========== 编辑/预览滚动锁定同步（rAF 逐帧 + 程序事件校验，无迟滞） ==========
    /**
     * 同步原理：
     * 1. 用户滚动 A 侧 → 记录 activeSide，逐帧(rAF)把比例同步到 B 侧，两侧滚动停稳后清除 activeSide；
     * 2. 程序写入 B.scrollTop 会触发 B 的 scroll 事件，此时若事件源的 scrollTop 与
     *    上次写入的目标值一致（±1px 误差），判定为程序回滚事件直接忽略，不产生反向同步。
     */
    handleEditScroll() {
      this.syncScroll('editor')
    },
    handlePreviewScroll() {
      this.syncScroll('preview')
    },
    syncScroll(source) {
      const ta = this.getNativeTextarea()
      const pv = this.$refs.editPreview
      if (!ta || !pv) return
      const srcEl = source === 'editor' ? ta : pv
      const dstEl = source === 'editor' ? pv : ta
      // 程序触发的回滚事件：位置等于上次写入值 → 忽略
      if (this._lastWritten && this._lastWritten.el === srcEl &&
          Math.abs(srcEl.scrollTop - this._lastWritten.top) <= 1) {
        return
      }
      // 另一侧尚在进行中的同步未结束 → 本次视为程序回滚，忽略
      if (this._activeSide && this._activeSide !== source) return
      if (!this._activeSide) {
        this._activeSide = source
        this._lastWritten = null
      }
      const srcMax = Math.max(0, srcEl.scrollHeight - srcEl.clientHeight)
      const dstMax = Math.max(0, dstEl.scrollHeight - dstEl.clientHeight)
      const ratio = srcMax === 0 ? 0 : srcEl.scrollTop / srcMax
      const target = Math.round(ratio * dstMax)
      this._lastWritten = { el: dstEl, top: target }
      // 逐帧写入，两侧任一停止滚动即结束本轮同步
      if (this._syncRaf) cancelAnimationFrame(this._syncRaf)
      const step = () => {
        const curMax = Math.max(0, srcEl.scrollHeight - srcEl.clientHeight)
        const curRatio = curMax === 0 ? 0 : srcEl.scrollTop / curMax
        const curTarget = Math.round(curRatio * Math.max(0, dstEl.scrollHeight - dstEl.clientHeight))
        if (Math.abs(dstEl.scrollTop - curTarget) > 0) {
          dstEl.scrollTop = curTarget
          this._lastWritten = { el: dstEl, top: curTarget }
        }
        const srcSettled = Math.abs(srcEl.scrollTop - (this._prevSrcTop || 0)) < 1
        this._prevSrcTop = srcEl.scrollTop
        this._syncRaf = requestAnimationFrame(() => {
          if (srcSettled) {
            this._activeSide = null
            this._prevSrcTop = 0
          } else {
            step()
          }
        })
      }
      step()
    },

    // ========== 编辑 ==========
    toggleEditMode() {
      if (this.currentDoc.id && !this.isMyDoc) {
        this.$message.warning('收藏的他人文档仅可查看，不能编辑')
        return
      }
      if (this.isEditing) {
        this.saveCurrentDoc()
        return
      }
      this.editDoc = {
        id: this.currentDoc.id,
        title: this.currentDoc.title,
        content: this.currentDoc.content || '',
        type: 2,
        parentId: this.currentDoc.parentId || '0',
        isPublic: this.currentDoc.isPublic
      }
      this.isEditing = true
    },
    saveCurrentDoc() {
      if (!this.editDoc.title || !this.editDoc.title.trim()) {
        this.$message.warning('标题不能为空')
        return
      }
      saveDoc({ ...this.editDoc, title: this.editDoc.title.trim() })
        .then(res => {
          this.$message.success('保存成功')
          this.isEditing = false
          this.currentDoc = res.data || this.editDoc
          this.loadTree()
        })
        .catch(() => {})
    },

    // ========== 双链 ==========
    handleContentClick(e) {
      const link = e.target.closest('.wiki-internal-double-link')
      if (!link) return
      const title = link.getAttribute('data-wiki-title')
      getDocByTitle(title)
        .then(res => this.openDoc(res.data.id, false))
        .catch(() => {
          this.$confirm(`未找到「${title}」，是否新建该文档？`, '双链跳转', { type: 'info' })
            .then(() => {
              const parentId = this.currentDoc.parentId || '0'
              saveDoc({ title, content: '', type: 2, parentId, isPublic: 0 })
                .then(res => {
                  this.$message.success('已创建')
                  this.loadTree()
                  if (res.data && res.data.id) this.openDoc(res.data.id, false)
                })
            })
            .catch(() => {})
        })
    },

    // ========== 导入/导出 ==========
    onImportClick() {
      this.triggerImport('0')
    },
    triggerImport(parentId) {
      this.importTargetFolderId = parentId || '0'
      this.$refs.fileInput && this.$refs.fileInput.click()
    },
    handleMdFileChange(e) {
      const file = e.target.files && e.target.files[0]
      if (!file) return
      const reader = new FileReader()
      reader.onload = event => {
        const content = event.target.result
        const title = file.name.replace(/\.md$/i, '')
        saveDoc({ title, content, type: 2, parentId: this.importTargetFolderId || '0', isPublic: 0 })
          .then(() => { this.$message.success('导入成功'); this.loadTree() })
          .catch(() => {})
      }
      reader.readAsText(file)
      e.target.value = ''
    },
    exportNode(data) {
      getDocDetail(data.id)
        .then(res => this.downloadMd(res.data.title, res.data.content))
        .catch(() => {})
    },
    downloadMd(title, content) {
      const blob = new Blob([content || ''], { type: 'text/markdown;charset=utf-8' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = (title || 'untitled') + '.md'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
    },

    // ========== 分隔线拖拽 ==========
    startResize(e) {
      e.preventDefault()
      this.isResizing = true
      const startX = e.clientX
      const startWidth = this.sidebarWidth
      const onMove = ev => {
        this.sidebarWidth = Math.min(600, Math.max(200, startWidth + ev.clientX - startX))
      }
      const onUp = () => {
        this.isResizing = false
        localStorage.setItem(SIDEBAR_WIDTH_KEY, String(this.sidebarWidth))
        document.removeEventListener('mousemove', onMove)
        document.removeEventListener('mouseup', onUp)
        document.body.style.cursor = ''
      }
      document.body.style.cursor = 'col-resize'
      document.addEventListener('mousemove', onMove)
      document.addEventListener('mouseup', onUp)
    }
  }
}
</script>

<style lang="scss" scoped>
.wiki-manager {
  display: flex;
  /* 贴底撑满 AppMain（100vh，无 StatusBar 占位） */
  height: 100vh;
  overflow: hidden;
  background: #f8fafc;

  &.is-resizing {
    user-select: none;
  }
}

/* ---------- 左侧边栏 ---------- */
.wiki-sidebar {
  display: flex;
  flex-direction: column;
  min-width: 200px;
  max-width: 600px;
  background: #fff;
  border-right: 1px solid #e5e7eb;
  box-shadow: 1px 0 2px rgba(0, 0, 0, 0.03);
  z-index: 10;
  flex-shrink: 0;
}
.sb-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  /* 固定高度：与个人模式（含导入按钮）时一致，切换公开模式不塌缩 */
  height: 56px;
  padding: 0 14px;
  border-bottom: 1px solid #f1f5f9;
  flex-shrink: 0;
}
.sb-title {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
}
.sb-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.sb-search {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 12px 4px;
}
.sb-public-switch {
  padding: 6px 12px;
}
.sb-tree {
  flex: 1;
  overflow: auto;
  padding: 6px 8px;
}
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px 0;
  color: #94a3b8;

  i {
    font-size: 44px;
    margin-bottom: 10px;
    color: #cbd5e1;
  }

  p {
    margin: 0;
    font-size: 13px;
  }

  &.empty-lg {
    padding: 80px 0;

    i {
      font-size: 64px;
    }
  }
}
.sb-footer {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 12px 14px;
  border-top: 1px solid #f1f5f9;
  background: #f8fafc;

  .footer-btn {
    flex: 1;
    border-radius: 10px;
  }

  /* 编辑按钮独占一行（在根文档/根文件夹按钮的下一行） */
  .footer-btn-full {
    flex-basis: 100%;
  }
}

/* ---------- 树节点 ---------- */
.wiki-sidebar ::v-deep .el-tree {
  background: transparent;
}
.tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex: 1;
  padding-right: 4px;
  font-size: 13px;
  min-width: 0;

  &.is-invalid .tree-node-label {
    color: #cbd5e1;
    text-decoration: line-through;
  }
}
.tree-node-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #475569;
}
.node-tag {
  margin-left: 4px;
  padding: 0 5px;
  height: 16px;
  line-height: 14px;
  border-radius: 8px;
  font-size: 10px;
  flex-shrink: 0;
}
.tree-node-actions {
  visibility: hidden;
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;

  ::v-deep .el-button {
    margin: 0 1px;
    padding: 0 2px;
  }
}
.tree-node:hover .tree-node-actions,
.flat-item:hover .tree-node-actions {
  visibility: visible;
}
.node-sort-btn {
  color: #94a3b8;

  &:hover {
    color: #6366f1;
  }
}
.tree-node-more {
  padding: 2px 5px;
  cursor: pointer;
  color: #94a3b8;
  transform: rotate(90deg);
}
.danger-item {
  color: #ef4444 !important;
}
.text-amber {
  color: #fbbf24;
}
.text-indigo {
  color: #818cf8;
}

/* ---------- 平铺流 ---------- */
.flat-list {
  display: flex;
  flex-direction: column;
}
.flat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 6px;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  font-size: 13px;

  &:hover {
    background: #f8fafc;
  }
}
.flat-item-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #475569;
  font-weight: 500;
}
.flat-item-meta {
  color: #94a3b8;
  font-size: 12px;
  white-space: nowrap;
}

/* ---------- 分隔线 ---------- */
.wiki-resizer {
  width: 6px;
  cursor: col-resize;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;

  &:hover .resizer-line,
  .resizer-line {
    width: 3px;
    height: 100%;
    background: transparent;
    border-radius: 2px;
  }
  &:hover .resizer-line {
    background: #c7d2fe;
  }
}

/* ---------- 右侧内容区 ---------- */
.wiki-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #fff;
}
.content-header {
  /* 与左侧顶栏（个人模式操作行）同高，保持左右顶行对齐 */
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  border-bottom: 1px solid #f1f5f9;
  background: rgba(248, 250, 252, 0.5);
  flex-shrink: 0;
}
.breadcrumb {
  font-size: 13px;
  color: #94a3b8;
  overflow: hidden;
  white-space: nowrap;
}
.crumb-root,
.crumb {
  cursor: pointer;

  &:hover {
    color: #6366f1;
  }
}
.crumb-sep {
  margin: 0 6px;
  font-size: 12px;
}
.crumb.is-last {
  color: #475569;
  font-weight: 500;
}
.update-time {
  color: #94a3b8;
  font-size: 12px;
  margin-left: 16px;
  flex-shrink: 0;
}
.content-body {
  flex: 1;
  overflow: auto;
  padding: 24px 32px;
}

/* ---------- 编辑：工具栏 + 左右分栏 ---------- */
.content-body.is-editing {
  display: flex;
  overflow: hidden;
  padding: 12px 16px;
}
.doc-edit {
  display: flex;
  flex-direction: column;
  flex: 1;
  width: 100%;
  min-height: 0;
}
.doc-edit-title {
  margin-bottom: 10px;
  flex-shrink: 0;

  ::v-deep input {
    font-size: 22px;
    font-weight: 700;
    border: none;
    border-bottom: 2px solid #e2e8f0;
    border-radius: 0;
    padding-left: 0;
  }
}
.edit-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 2px;
  padding: 4px 6px;
  border: 1px solid #e2e8f0;
  border-bottom: none;
  border-radius: 8px 8px 0 0;
  background: #f8fafc;
  flex-shrink: 0;
}
.tb-btn {
  min-width: 28px;
  height: 26px;
  padding: 0 6px;
  border: none;
  background: transparent;
  border-radius: 4px;
  font-size: 13px;
  line-height: 1;
  color: #475569;
  cursor: pointer;
  font-family: inherit;

  &:hover {
    background: #e2e8f0;
    color: #1e293b;
  }
}
.tb-bold {
  font-weight: 700;
}
.tb-italic {
  font-style: italic;
}
.tb-strike {
  text-decoration: line-through;
}
.tb-sep {
  width: 1px;
  height: 16px;
  background: #e2e8f0;
  margin: 0 5px;
}
.tb-flex {
  flex: 1;
}
.tb-count {
  font-size: 12px;
  color: #94a3b8;
  padding-right: 6px;
}
.edit-panels {
  flex: 1;
  display: flex;
  min-height: 0;
  border: 1px solid #e2e8f0;
  border-radius: 0 0 8px 8px;
  overflow: hidden;
  background: #fff;
}
.edit-panel-editor {
  flex: 1;
  min-width: 0;
  height: 100%;
  resize: none;
  border: none;
  outline: none;
  border-radius: 0;
  padding: 16px 18px;
  font-family: Consolas, Monaco, monospace;
  font-size: 13px;
  line-height: 1.8;
  color: #334155;
  border-right: 1px solid #e2e8f0;
  background: #fff;
}
.edit-panel-preview {
  flex: 1;
  min-width: 0;
  overflow: auto;
  padding: 16px 20px;
}

/* ---------- 文档预览 ---------- */
.doc-view-title {
  margin: 0 0 20px;
  font-size: 26px;
  font-weight: 800;
  color: #1e293b;
  letter-spacing: -0.02em;
}

/* ---------- 渲染样式 ---------- */
.rendered-md {
  line-height: 1.8;
  color: #334155;
}
.rendered-md ::v-deep h1,
.rendered-md ::v-deep h2 {
  border-bottom: 1px solid #e2e8f0;
  padding-bottom: 6px;
  color: #1e293b;
}
.rendered-md ::v-deep pre {
  background: #f1f5f9;
  padding: 14px;
  border-radius: 8px;
  overflow: auto;
}
.rendered-md ::v-deep code {
  background: #f1f5f9;
  padding: 2px 5px;
  border-radius: 4px;
  font-size: 13px;
}
.rendered-md ::v-deep pre code {
  padding: 0;
  background: transparent;
}
.rendered-md ::v-deep blockquote {
  margin: 10px 0;
  padding: 6px 14px;
  border-left: 4px solid #818cf8;
  color: #64748b;
  background: #f8fafc;
  border-radius: 0 6px 6px 0;
}
.rendered-md ::v-deep .md-table {
  border-collapse: collapse;
  margin: 10px 0;
}
.rendered-md ::v-deep .md-table th,
.rendered-md ::v-deep .md-table td {
  border: 1px solid #e2e8f0;
  padding: 7px 14px;
}
.rendered-md ::v-deep img {
  max-width: 100%;
}
.rendered-md ::v-deep .wiki-internal-double-link {
  color: #6366f1;
  text-decoration: none;
  border-bottom: 1px dashed #818cf8;

  &:hover {
    color: #a5b4fc;
  }
}
</style>
