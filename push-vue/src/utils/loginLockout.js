/**
 * 登录失败次数与锁定（本地 localStorage，防简单爆破）
 * 连续失败 6 次锁定 2 分钟
 */

const KEY_FAIL = 'push_login_fail_count'
const KEY_LOCK_UNTIL = 'push_login_lock_until'

export function getLockState() {
  const now = Date.now()
  const lockUntil = Number(localStorage.getItem(KEY_LOCK_UNTIL) || 0)
  if (lockUntil > now) {
    return {
      locked: true,
      remainingMs: lockUntil - now,
      failCount: Number(localStorage.getItem(KEY_FAIL) || 0)
    }
  }
  // 锁定已过期：清零
  if (lockUntil > 0 && lockUntil <= now) {
    localStorage.removeItem(KEY_LOCK_UNTIL)
    localStorage.removeItem(KEY_FAIL)
  }
  return {
    locked: false,
    remainingMs: 0,
    failCount: Number(localStorage.getItem(KEY_FAIL) || 0)
  }
}

/** 登录失败一次（验证码错误、账号密码错误等） */
export function recordLoginFailure() {
  const fail = Number(localStorage.getItem(KEY_FAIL) || 0) + 1
  localStorage.setItem(KEY_FAIL, String(fail))
  if (fail >= 6) {
    const until = Date.now() + 2 * 60 * 1000
    localStorage.setItem(KEY_LOCK_UNTIL, String(until))
    return { locked: true, failCount: fail, lockUntilMs: until }
  }
  return { locked: false, failCount: fail, lockUntilMs: 0 }
}

/** 登录成功：清零 */
export function clearLoginFailures() {
  localStorage.removeItem(KEY_FAIL)
  localStorage.removeItem(KEY_LOCK_UNTIL)
}
