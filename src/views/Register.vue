<template>
  <div class="register-container">
    <h2>注册</h2>
    <form @submit.prevent="handleRegister" class="register-form">
      <div class="form-group">
        <label>用户名</label>
        <input type="text" v-model="form.username" placeholder="请输入用户名" />
      </div>
      
      <div class="form-group">
        <label>密码</label>
        <input type="password" v-model="form.password" placeholder="请输入密码 (至少6位)" />
      </div>

      <div class="form-group">
        <label>确认密码</label>
        <input type="password" v-model="form.confirmPassword" placeholder="请再次输入密码" />
      </div>

      <button type="submit" :disabled="isLoading" class="register-btn">
        {{ isLoading ? '注册中...' : '注册' }}
      </button>

      <div class="footer-links">
        <router-link to="/login">已有账号？去登录</router-link>
      </div>
    </form>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
// 假设你们的注册接口也在 auth.js 里，叫 register
import { register } from '@/api/auth' 

const router = useRouter()

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const isLoading = ref(false)

const handleRegister = async () => {
  // 1. 前端正则与基础校验
  if (!form.username.trim()) return alert('用户名不能为空')
  if (form.password.length < 8 || form.password.length > 32) return alert('密码长度需为 8-32 位')
  if (form.password !== form.confirmPassword) return alert('两次输入的密码不一致')

  try {
    isLoading.value = true
    
    // 2. 调用注册接口
    await register({
      username: form.username,
      password: form.password
    })
    
    // 3. 注册成功提示并跳转登录页
    alert('注册成功，请登录')
    router.push('/login')
    
  } catch (error) {
    console.error('注册失败', error)
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
/* 可以直接复用你 Login.vue 里的样式 */
.register-container { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100vh; padding: 20px; }
.register-form { width: 100%; max-width: 320px; display: flex; flex-direction: column; gap: 15px; }
.form-group { display: flex; flex-direction: column; gap: 5px; }
.form-group input { padding: 10px; border: 1px solid #ccc; border-radius: 4px; }
.register-btn { padding: 12px; background-color: #10b981; color: white; border: none; border-radius: 4px; cursor: pointer; }
.register-btn:disabled { background-color: #6ee7b7; cursor: not-allowed; }
.footer-links { text-align: center; margin-top: 10px; font-size: 14px; color: #666; }
</style>