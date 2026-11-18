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

  // 退出登录
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, setLoginInfo, logout }
})
