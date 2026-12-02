import Vue from 'vue'
import Element from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import 'normalize.css/normalize.css'
import '@/styles/index.scss'

import App from './App'
// store 必须先于 router 导入：store/modules/permission.js 顶层引用了 @/router 的 constantRoutes，
// 若 router 先加载，会经 Layout -> UserBar -> api/user -> utils/request -> store 提前触发 permission
// 模块求值，此时 router 模块尚未执行完（循环依赖），constantRoutes 为 undefined，
// 导致 Sidebar 渲染时 sidebarRoutes.filter 报 TypeError
import store from './store'
import router from './router'

Vue.use(Element, { size: 'medium' })

Vue.config.productionTip = false

new Vue({
  el: '#app',
  router,
  store,
  render: h => h(App)
})
