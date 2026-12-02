/**
 * 当前操作人工号管理（7 位工号）
 * 约定：无登录体系，操作人身份通过 7 位工号标识；
 * 请求拦截器统一将其放入 HTTP Header 的 token 字段传输给后端。
 *
 * 存储策略：localStorage + 10 天过期时间戳，过期自动清理并回落默认工号。
 * 校验规则：/^\d{7}$/，仅接受纯 7 位数字。
 */
const USER_TOKEN_KEY = 'app_current_emp_no'
const USER_TOKEN_EXPIRE_KEY = 'app_current_emp_no_expire_at'
const DEFAULT_EMP_NO = '2036377'
const TEN_DAYS_MS = 10 * 24 * 60 * 60 * 1000

function isValidEmpNo(empNo) {
  return /^\d{7}$/.test(empNo || '')
}

function clearStoredEmpNo() {
  localStorage.removeItem(USER_TOKEN_KEY)
  localStorage.removeItem(USER_TOKEN_EXPIRE_KEY)
}

/**
 * 读取当前工号；无值/非法/过期时回落到默认工号并重新计时
 */
export function getCurrentEmpNo() {
  const stored = localStorage.getItem(USER_TOKEN_KEY)
  const expireAt = Number(localStorage.getItem(USER_TOKEN_EXPIRE_KEY) || 0)
  const now = Date.now()

  if (!stored || !isValidEmpNo(stored) || !expireAt || now > expireAt) {
    clearStoredEmpNo()
    localStorage.setItem(USER_TOKEN_KEY, DEFAULT_EMP_NO)
    localStorage.setItem(USER_TOKEN_EXPIRE_KEY, String(now + TEN_DAYS_MS))
    return DEFAULT_EMP_NO
  }

  return stored
}

/**
 * 设置当前工号（界面切换工号入口）
 * 非法工号直接抛错，不做静默兜底
 */
export function setCurrentEmpNo(empNo) {
  if (!isValidEmpNo(empNo)) {
    throw new Error('员工号必须是7位数字')
  }
  localStorage.setItem(USER_TOKEN_KEY, empNo)
  localStorage.setItem(USER_TOKEN_EXPIRE_KEY, String(Date.now() + TEN_DAYS_MS))
  // 广播切换事件，页面内监听（window.addEventListener('emp-no-change', ...)）以刷新数据
  window.dispatchEvent(new CustomEvent('emp-no-change', { detail: { empNo } }))
}

export function getDefaultEmpNo() {
  return DEFAULT_EMP_NO
}

export function isEmpNoValid(empNo) {
  return isValidEmpNo(empNo)
}
