import { defineStore } from 'pinia'
import { ref } from 'vue'

// 刷新后从本地恢复，避免页面拿不到用户 id（打卡/音瓶都按 userId 区分数据）
function readCachedUserInfo() {
  try {
    return JSON.parse(localStorage.getItem('userInfo') || '{}') || {}
  } catch {
    return {}
  }
}

export const useUserStore = defineStore('user', () => {
  // 从本地存储恢复 token，防止刷新丢失
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(readCachedUserInfo())

  // 登录成功后的动作：保存信息到内存和本地
  const setLoginInfo = (newToken, info = {}) => {
    token.value = newToken
    userInfo.value = info
    localStorage.setItem('token', newToken) // 持久化
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  /**
   * 用本地 token 调一次 GET /api/auth/me：
   * - 成功：同步最新用户资料，保证打卡/音瓶拿到的用户 id 是真实有效的
   * - 401：request.js 会清掉登录态，路由守卫随后把用户送回登录页
   * - 网络异常：保留本地缓存，不阻塞页面
   */
  const restoreSession = async () => {
    if (!token.value) return
    try {
      // 动态引入请求层，避免把 axios 打进首屏主包
      const { getCurrentUser } = await import('../api/auth')
      const res = await getCurrentUser()
      if (res.code === 200 && res.data) {
        userInfo.value = res.data
        localStorage.setItem('userInfo', JSON.stringify(res.data))
      }
    } catch (error) {
      console.warn('校验登录态失败，先使用本地缓存：', error)
    }
  }

  // 退出登录
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, setLoginInfo, restoreSession, logout }
})
