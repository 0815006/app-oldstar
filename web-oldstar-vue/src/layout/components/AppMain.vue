<template>
  <section class="app-main">
    <router-view />
  </section>
</template>

<script>
export default {
  name: 'AppMain'
}
</script>

<style lang="scss" scoped>
.app-main {
  height: 100vh;
  width: 100%;
  position: relative;
  overflow: auto;
}
</style>
