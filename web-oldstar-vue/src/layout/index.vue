<template>
  <div class="layout">
    <sidebar />
    <app-main />
  </div>
</template>

<script>
import Sidebar from '@/layout/components/Sidebar'
import AppMain from '@/layout/components/AppMain'
export default {
  name: 'Layout',
  components: { AppMain, Sidebar }
}
</script>

<style scoped lang="scss">
.layout {
  position: relative;
  height: 100%;
  display: flex;
}
</style>
