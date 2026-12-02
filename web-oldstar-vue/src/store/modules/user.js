import { getSysUser } from '@/api/user'
import { setCurrentEmpNo, getCurrentEmpNo, isEmpNoValid } from '@/utils/currentUser'

/**
 * 用户模块：当前选中的用户（记录在 sys_user 表）
 * 工号/姓名/部门 对应 user_id / username / department
 * 仅通过输入 7 位工号切换：表中无此人时仅记录工号，姓名/部门留空
 *
 * 工号即请求身份（token header）：以本模块左下角选中的工号为准，
 * 初始化与切换时同步写入 utils/currentUser（localStorage app_current_emp_no），
 * axios 拦截器据此把工号放入后续请求的 token header。
 */
const STORAGE_KEY = 'oldstar_current_user'

function loadSaved() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null')
  } catch (e) {
    return null
  }
}

// 初始化：页面刷新后，将左下角已选用户的工号同步为请求身份（token header），
// 保证首次请求携带的工号与左下角显示一致（而非 currentUser 的默认兜底工号）
const savedUser = loadSaved()
if (savedUser && isEmpNoValid(savedUser.userId)) {
  setCurrentEmpNo(savedUser.userId)
}

const state = {
  // 当前用户 { userId, username, department }；username/department 可能为空（手动输入工号且表中无此人）
  currentUser: savedUser
}

const mutations = {
  SET_CURRENT_USER(state, user) {
    state.currentUser = user
  }
}

const actions = {
  /**
   * 按工号切换当前用户
   * 表中存在：回显工号/姓名/部门；不存在：仅记录工号，其余字段空着
   */
  SwitchUser({ commit }, userId) {
    const id = (userId || '').trim()
    if (!id) return Promise.resolve(null)
    return getSysUser(id).then(res => {
      const u = res.data
      let user
      if (u && u.userId) {
        user = { userId: u.userId, username: u.username || '', department: u.department || '' }
      } else {
        user = { userId: id, username: '', department: '' }
      }
      commit('SET_CURRENT_USER', user)
      localStorage.setItem(STORAGE_KEY, JSON.stringify(user))
      // 同步请求身份：后续请求 token header 携带该工号
      try {
        setCurrentEmpNo(user.userId)
      } catch (e) {
        return Promise.reject(e)
      }
      return user
    })
  },
  /**
   * 清空当前用户（回到"未选择"状态）
   */
  ClearUser({ commit }) {
    commit('SET_CURRENT_USER', null)
    localStorage.removeItem(STORAGE_KEY)
    // 身份回落到默认工号，保证后续请求 token header 始终是合法 7 位数字
    setCurrentEmpNo(getCurrentEmpNo())
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
