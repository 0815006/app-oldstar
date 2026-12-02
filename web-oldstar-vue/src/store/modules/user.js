import { getSysUser } from '@/api/user'

/**
 * 用户模块：当前选中的用户（记录在 sys_user 表）
 * 工号/姓名/部门 对应 user_id / username / department
 * 仅通过输入 7 位工号切换：表中无此人时仅记录工号，姓名/部门留空
 */
const STORAGE_KEY = 'oldstar_current_user'

function loadSaved() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null')
  } catch (e) {
    return null
  }
}

const state = {
  // 登录 token（预留，登录功能接入后由登录接口写入）
  token: '',
  // 当前用户 { userId, username, department }；username/department 可能为空（手动输入工号且表中无此人）
  currentUser: loadSaved()
}

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token || ''
  },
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
      return user
    })
  },
  /**
   * 清空当前用户（回到"未选择"状态）
   */
  ClearUser({ commit }) {
    commit('SET_CURRENT_USER', null)
    localStorage.removeItem(STORAGE_KEY)
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
