import axios from 'axios'
import { Message } from 'element-ui'
import { getCurrentEmpNo } from '@/utils/currentUser'

// create an axios instance
const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API, // url = base url + request url
  timeout: 600 * 1000 // request timeout
})

// request interceptor（无登录体系：token header 携带当前操作人 7 位工号）
service.interceptors.request.use(
  config => {
    config.headers['token'] = getCurrentEmpNo()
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
    // 兼容 code === 0 / 'success' / 200 / '200' 视为成功
    if (res.code !== 0 && res.code !== 'success' && res.code !== 200 && res.code !== '200') {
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

export default service
