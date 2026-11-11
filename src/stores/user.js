import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 从本地存储恢复 token，防止刷新丢失
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref({})

  // 登录成功后的动作：保存信息到内存和本地
  const setLoginInfo = (newToken, info) => {
    token.value = newToken
    userInfo.value = info
    localStorage.setItem('token', newToken) // 持久化
  }

  // 退出登录
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
  }

  return { token, userInfo, setLoginInfo, logout }
})