/**
 * 当前用户标识。
 *
 * 打卡记录、周报、历史页都以这个值为本地存储的 key，优先用登录用户 id；
 * 登录接口还没返回 user 时，从 JWT 的 sub 兜底，避免刷新后变成 guest。
 * 这里只用于前端本地缓存，服务端身份仍由 JWT 校验。
 */
export function currentUserId() {
  const info = readUserInfo()
  if (info.id != null) return String(info.id)

  const token = localStorage.getItem('token')
  if (token) {
    try {
      const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
      const padded = base64.padEnd(base64.length + (4 - (base64.length % 4)) % 4, '=')
      const payload = JSON.parse(atob(padded))
      if (payload.sub) return String(payload.sub)
    } catch {
      // token 结构异常时继续走下面的兜底
    }
  }

  return info.username ? String(info.username) : 'guest'
}

function readUserInfo() {
  try {
    return JSON.parse(localStorage.getItem('userInfo') || '{}') || {}
  } catch {
    return {}
  }
}
