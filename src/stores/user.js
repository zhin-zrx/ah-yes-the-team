import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 从本地存储恢复 token 和 userInfo，防止刷新丢失
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo')) || {})

  // 登录成功后的动作：保存信息到内存和本地
  const setLoginInfo = (newToken, info) => {
    token.value = newToken
    userInfo.value = info
    // 持久化 token 和 userInfo
    localStorage.setItem('token', newToken)
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  // 退出登录
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    // 清理本地存储
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, setLoginInfo, logout }
})