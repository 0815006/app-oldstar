<template>
  <div class="sidebar-item">
    <!-- 单层扁平菜单：所有可见子路由渲染为顶层菜单项 -->
    <el-menu-item
      v-for="child in visibleChildren"
      :key="child.path"
      :index="resolvePath(child.path)"
      @click="navigateTo(resolvePath(child.path))"
    >
      <i v-if="child.meta && child.meta.icon" :class="child.meta.icon" />
      <span slot="title">{{ child.meta ? child.meta.title : '' }}</span>
    </el-menu-item>
  </div>
</template>

<script>
export default {
  name: 'SidebarItem',
  props: {
    item: {
      type: Object,
      required: true
    },
    basePath: {
      type: String,
      default: ''
    }
  },
  computed: {
    visibleChildren() {
      return (item => (item.children || []).filter(c => !c.hidden))(this.item)
    }
  },
  methods: {
    resolvePath(routePath) {
      if (!routePath) return this.basePath
      if (/^https?:\/\//.test(routePath)) return routePath
      return this.basePath ? `${this.basePath}/${routePath}`.replace(/\/+/g, '/') : routePath
    },
    navigateTo(path) {
      this.$router.push(path).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.sidebar-item i[class^='el-icon'] {
  margin-right: 8px;
}
</style>
