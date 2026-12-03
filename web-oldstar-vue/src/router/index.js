import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

/* Layout */
import Layout from '@/layout/index'

/**
 * constantRoutes 静态路由
 */
export const constantRoutes = [
  {
    path: '/',
    component: Layout,
    redirect: '/health',
    children: [
      {
        path: 'health',
        name: 'Health',
        component: () => import('@/views/health/index'),
        meta: { title: '健康检查', icon: 'dashboard' }
      },
      {
        path: 'wiki',
        name: 'Wiki',
        component: () => import('@/views/wiki/index'),
        meta: { title: 'Wiki 文档', icon: 'documentation' }
      }
    ]
  },
  {
    path: '/404',
    component: () => import('@/views/error-page/404'),
    hidden: true
  },
  { path: '*', redirect: '/404', hidden: true }
]

const createRouter = () =>
  new Router({
    mode: 'hash',
    scrollBehavior: () => ({ y: 0 }),
    routes: constantRoutes
  })

const router = createRouter()

export default router
