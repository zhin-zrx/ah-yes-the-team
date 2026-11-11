<template>
  <div class="auth-container">
    <div class="auth-card">
      <h2 class="title">开启心旅 🌱</h2>
      <p class="subtitle">创建一个属于你的情绪避风港</p>

      <form @submit.prevent="handleRegister" class="form-box">
        <div class="input-group">
          <label>用户名</label>
          <input type="text" v-model="form.username" placeholder="设置你的用户名" required />
        </div>

        <div class="input-group">
          <label>密码</label>
          <input type="password" v-model="form.password" placeholder="设置密码（至少6位）" required />
        </div>

        <div class="input-group">
          <label>确认密码</label>
          <input type="password" v-model="form.confirmPassword" placeholder="请再次输入密码" required />
        </div>

        <button type="submit" class="btn-primary" :disabled="isLoading">
          {{ isLoading ? '注册中...' : '注 册' }}
        </button>
      </form>

      <div class="footer-link">
        已有账号？<router-link to="/login">去登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const isLoading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const handleRegister = async () => {
  if (form.password.length < 6) {
    alert('密码长度不能少于6位')
    return
  }
  if (form.password !== form.confirmPassword) {
    alert('两次输入的密码不一致！')
    return
  }

  isLoading.value = true
  // 模拟注册成功
  setTimeout(() => {
    alert('模拟注册成功，请前往登录！')
    router.push('/login')
    isLoading.value = false
  }, 1000)
}
</script>

<style scoped>
/* 样式和登录页基本一样 */
.auth-container {
  height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #fdfbfb 0%, #ebedee 100%);
}
.auth-card {
  width: 400px; background: #fff; padding: 40px;
  border-radius: 16px; box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05);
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