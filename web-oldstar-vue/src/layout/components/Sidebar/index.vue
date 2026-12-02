<template>
  <div class="sidebar">
    <header>
      <div class="header-title">{{ title }}</div>
    </header>

    <el-menu
      class="my-menu"
      :default-active="activeMenu"
      mode="vertical"
      :collapse="isCollapse"
      :unique-opened="true"
      :collapse-transition="false"
    >
      <sidebar-item v-for="route in menuRoutes" :key="route.path" :item="route" :base-path="route.path" />
    </el-menu>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import SidebarItem from './SidebarItem'

export default {
  name: 'Sidebar',
  components: { SidebarItem },
  data() {
    return {
      isCollapse: false
    }
  },
  computed: {
    ...mapState({
      sidebarRoutes: state => state.permission.routes
    }),
    title() {
      return this.$store.state.app ? this.$store.state.app.title : 'Oldstar 工作台'
    },
    activeMenu() {
      const route = this.$route
      const { meta, path } = route
      if (meta && meta.activeMenu) {
        return meta.activeMenu
      }
      return path
    },
    menuRoutes() {
      // 防御：循环依赖等极端情况下 routes 可能尚未就绪，避免渲染报错
      return (this.sidebarRoutes || []).filter(route => !route.hidden)
    }
  }
}
</script>

<style lang="scss" scoped>
.sidebar {
  width: 260px;
  // 底部留出 UserBar（用户信息栏）的空间
  height: calc(100vh - 65px);
  min-height: 0;
  background: #fff;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.06);
  display: flex;
  flex-direction: column;
  z-index: 10;

  header {
    height: 60px;
    display: flex;
    align-items: center;
    padding: 0 20px;
    border-bottom: 1px solid #f0f0f0;

    .header-title {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
  }

  .my-menu {
    flex: 1;
    border-right: none;
    overflow-y: auto;
  }
}
</style>
