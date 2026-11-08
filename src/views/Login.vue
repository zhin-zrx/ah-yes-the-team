<template>
  <div class="auth-container">
    <div class="auth-card">
      <h2 class="title">欢迎回来 🌿</h2>
      <p class="subtitle">在这里，安放你的每一种情绪</p>

      <form @submit.prevent="handleLogin" class="form-box">
        <div class="input-group">
          <label>用户名</label>
          <input type="text" v-model="form.username" placeholder="请输入用户名" required />
        </div>

        <div class="input-group">
          <label>密码</label>
          <input type="password" v-model="form.password" placeholder="请输入密码" required />
        </div>

        <button type="submit" class="btn-primary" :disabled="isLoading">
          {{ isLoading ? '登录中...' : '登 录' }}
        </button>
      </form>

      <div class="footer-link">
        还没有账号？<router-link to="/register">去注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const isLoading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const handleLogin = async () => {
  if (!form.username || !form.password) {
    alert('请填写完整信息')
    return
  }
  
  isLoading.value = true
  try {
    const res = await login(form)
    
    // 【重点】这里需要根据你们后端真实的返回格式来写！
    // 如果你不知道格式，先在浏览器按F12看Network里那个接口的Response长什么样
    if (res.code === 200 || res.code === 0) { 
      // 假设成功返回的数据是 { code: 200, data: { token, userInfo } }
      userStore.setLoginInfo(res.data.token, res.data.userInfo || { username: form.username })
      alert('登录成功！')
      router.push('/home') 
    } else {
      alert(res.message || '登录失败')
    }
  } catch (error) {
    console.error(error)
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
/* 基础布局 */
.auth-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #fdfbfb 0%, #ebedee 100%);
}
.auth-card {
  width: 400px;
  background: #fff;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05);
}
.title { text-align: center; color: #333; margin-bottom: 8px; font-size: 24px; }
.subtitle { text-align: center; color: #888; font-size: 14px; margin-bottom: 30px; }
.input-group { margin-bottom: 20px; }
.input-group label { display: block; font-size: 14px; color: #555; margin-bottom: 8px; }
.input-group input {
  width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 8px;
  font-size: 14px; outline: none; transition: border 0.3s; box-sizing: border-box;
}
.input-group input:focus { border-color: #7eb29e; }
.btn-primary {
  width: 100%; padding: 12px; background: #7eb29e; color: white;
  border: none; border-radius: 8px; font-size: 16px; cursor: pointer;
  transition: background 0.3s; margin-top: 10px;
}
.btn-primary:hover { background: #689b87; }
.btn-primary:disabled { background: #ccc; cursor: not-allowed; }
.footer-link { text-align: center; margin-top: 20px; font-size: 14px; color: #666; }
.footer-link a { color: #7eb29e; text-decoration: none; font-weight: bold; }
</style>