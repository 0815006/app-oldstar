<template>
  <div class="sidebar-item">
    <!-- 只有一个子菜单且不 alwaysShow：直接渲染叶子 -->
    <template v-if="hasOneShowingChild(item.children) && !item.alwaysShow">
      <el-menu-item
        v-if="onlyOneChild && !onlyOneChild.hidden"
        :index="resolvePath(onlyOneChild.path)"
        @click="navigateTo(resolvePath(onlyOneChild.path))"
      >
        <i v-if="onlyOneChild.meta && onlyOneChild.meta.icon" :class="onlyOneChild.meta.icon" />
        <span slot="title">{{ onlyOneChild.meta ? onlyOneChild.meta.title : '' }}</span>
      </el-menu-item>
    </template>

    <!-- 有多个子菜单：渲染子菜单组 -->
    <el-submenu v-else :index="resolvePath(item.path)">
      <template slot="title">
        <i v-if="item.meta && item.meta.icon" :class="item.meta.icon" />
        <span>{{ item.meta ? item.meta.title : '' }}</span>
      </template>
      <template v-for="child in item.children">
        <sidebar-item
          v-if="!child.hidden"
          :key="child.path"
          :item="child"
          :base-path="resolvePath(child.path)"
        />
      </template>
    </el-submenu>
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
  data() {
    return {
      onlyOneChild: null
    }
  },
  methods: {
    hasOneShowingChild(children = []) {
      const showingChildren = (children || []).filter(item => !item.hidden)
      if (showingChildren.length === 1) {
        this.onlyOneChild = showingChildren[0]
        return true
      }
      return false
    },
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
