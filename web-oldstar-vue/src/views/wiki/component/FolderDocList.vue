<template>
  <div v-loading="loading" class="folder-doc-list">
    <div class="fdl-header">
      <span class="fdl-title">📁 {{ folderTitle }}</span>
      <span class="fdl-actions">
        <el-button size="mini" icon="el-icon-document-add" @click="$emit('create-doc')">新建文档</el-button>
        <el-button size="mini" icon="el-icon-upload2" @click="$emit('import-markdown')">导入 .md</el-button>
      </span>
    </div>
    <div v-if="!children || children.length === 0" class="fdl-empty">
      <i class="el-icon-folder-opened" />
      <p>空文件夹</p>
    </div>
    <div v-else class="fdl-grid">
      <div
        v-for="item in children"
        :key="item.id"
        class="fdl-card"
        :class="item.type === 1 ? 'is-folder' : 'is-doc'"
        @click="$emit('select-node', item)"
      >
        <span class="fdl-card-icon">{{ item.type === 1 ? '📁' : '📄' }}</span>
        <span class="fdl-card-title">{{ item.title }}</span>
        <el-tag v-if="item.isPublic === 1" size="mini" type="success" class="fdl-card-tag">公开</el-tag>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FolderDocList',
  props: {
    folderTitle: { type: String, default: '' },
    children: { type: Array, default: () => [] },
    loading: { type: Boolean, default: false }
  }
}
</script>

<style scoped>
.fdl-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0;
  color: #94a3b8;
}
.fdl-empty i {
  font-size: 36px;
  margin-bottom: 8px;
  color: #cbd5e1;
}
.fdl-empty p {
  margin: 0;
  font-size: 13px;
}
.fdl-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.fdl-title {
  font-weight: 600;
  font-size: 15px;
}
.fdl-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 12px;
}
.fdl-card {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  cursor: pointer;
  background: #fff;
  transition: box-shadow 0.2s, border-color 0.2s;
}
.fdl-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
.fdl-card.is-folder:hover {
  border-color: #e6a23c;
}
.fdl-card.is-doc:hover {
  border-color: #409eff;
}
.fdl-card-icon {
  margin-right: 8px;
}
.fdl-card-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.fdl-card-tag {
  margin-left: 6px;
}
</style>
