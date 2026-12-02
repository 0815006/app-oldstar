<template>
  <div class="layout">
    <div class="layout-left">
      <sidebar />
      <user-bar />
    </div>
    <app-main />
  </div>
</template>

<script>
import Sidebar from '@/layout/components/Sidebar'
import AppMain from '@/layout/components/AppMain'
import UserBar from '@/layout/components/UserBar'
export default {
  name: 'Layout',
  components: { AppMain, Sidebar, UserBar }
}
</script>

<style scoped lang="scss">
.layout {
  position: relative;
  height: 100%;
  display: flex;
}

.layout-left {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}
</style>
