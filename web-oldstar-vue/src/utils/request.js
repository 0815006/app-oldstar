import axios from 'axios'
import { Message } from 'element-ui'
import store from '@/store'
import router from '../router'

// create an axios instance
const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API, // url = base url + request url
  timeout: 600 * 1000 // request timeout
})

// request interceptor
service.interceptors.request.use(
  config => {
    // do something before request is sent
    config.headers['token'] = store.getters.token || ''
    return config
  },
  error => {
    // do something with request error
    console.log(error) // for debug
    return Promise.reject(error)
  }
)

// response interceptor
service.interceptors.response.use(
  /**
   * Determine the request status by custom code
   * Here is just an example
   * You can also judge the status by HTTP Status Code
   */
  response => {
    let res = response.data
    const reqUrl = response.config.url || ''
    // 文件下载/导出接口按 URL 关键字返回完整 response
    const url = ['export', 'download', 'dowload', '/export']
    if (url.some(item => reqUrl.indexOf(item) !== -1)) {
      res = response
      if (res.status === 200) {
        return Promise.resolve(res)
      }
    }
    // 兼容 code === 0 / 'success' / 200 / '200' 视为成功（对齐原系统）
    if (res.code !== 0 && res.code !== 'success' && res.code !== 200 && res.code !== '200') {
      if (res.code === 9) {
        // 登录失效：重置 token 并跳转登录页
        if (store.dispatch && store._actions && store._actions['user/resetToken']) {
          store.dispatch('user/resetToken')
        }
        reloadToLogin()
        return Promise.reject(new Error(res.message || 'Error'))
      }
      Message({
        message: res.message || res.msg || '系统错误',
        type: 'error',
        duration: 5 * 1000
      })
      return Promise.reject(new Error(res.message || res.msg || 'Error'))
    } else {
      return res
    }
  },
  error => {
    console.log('err' + error) // for debug
    const err = error.message
    // 细化返回提示
    let msg = ''
    // 系统超时
    if (err.indexOf('timeout') > -1) {
      msg = '系统请求超时'
    }
    if (!msg && err.indexOf('404') > -1) {
      msg = '请求资源错误'
    }
    if (!msg) {
      msg = '系统错误'
    }
    // 401 错误过滤掉不提示
    if (err.indexOf('401') > -1) {
      return Promise.reject(error)
    }
    Message({
      message: msg,
      type: 'error',
      duration: 5 * 1000
    })
    return Promise.reject(error)
  }
)

/**
 * 跳转登录页（对齐原系统 reloadToLogin 行为）
 */
function reloadToLogin() {
  const loginRoute = router.options.routes && router.options.routes.find(r => r.path === '/login')
  if (loginRoute) {
    router.push('/login')
  } else {
    // 当前脚手架无登录页，仅输出提示
    console.warn('登录已失效，请重新登录')
  }
}

export default service
