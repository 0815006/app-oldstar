import request from '@/utils/request'

/**
 * 健康检查
 */
export function getHealth() {
  return request({
    url: '/health',
    method: 'get'
  })
}
