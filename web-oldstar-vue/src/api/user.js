import request from '@/utils/request'

/**
 * 用户列表（左下角用户切换栏数据源，来自 sys_user 表）
 * @param {string} keyword 可选，模糊匹配工号/姓名/部门
 */
export function listSysUser(keyword) {
  return request({
    url: '/api/sysUser/list',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 按工号查询单个用户
 * @param {string} userId 工号
 */
export function getSysUser(userId) {
  return request({
    url: '/api/sysUser/get',
    method: 'get',
    params: { userId }
  })
}
