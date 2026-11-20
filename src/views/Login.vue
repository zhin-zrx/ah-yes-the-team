<template>
  <div class="login-container">
    <h2>登录</h2>
    <form @submit.prevent="handleLogin" class="login-form">
      <div class="form-group">
        <label>用户名</label>
        <input 
          type="text" 
          v-model="form.username" 
          placeholder="请输入用户名" 
        />
      </div>
      
      <div class="form-group">
        <label>密码</label>
        <input 
          type="password" 
          v-model="form.password" 
          placeholder="请输入密码" 
        />
      </div>

      <button 
        type="submit" 
        :disabled="isLoading" 
        class="login-btn"
      >
        {{ isLoading ? '登录中...' : '登录' }}
      </button>

      <div class="footer-links">
        <router-link to="/register">还没有账号？去注册</router-link>
      </div>
    </form>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
// 假设你们的登录接口写在 src/api/auth.js 中，如果路径不同请自行修改
import { login } from '@/api/auth' 

const router = useRouter()
const userStore = useUserStore()

// 表单数据
const form = reactive({
  username: '',
  password: ''
})

// 提交 Loading 状态，防止重复提交
const isLoading = ref(false)

const handleLogin = async () => {
  // 1. 前端基础校验（防止空值提交）
  if (!form.username.trim() || !form.password.trim()) {
    alert('用户名和密码不能为空')
    return
  }

    try {
    isLoading.value = true // 开启 loading
    
    // 2. 调用后端接口（恢复成真实的接口调用）
    const res = await login(form)
    
    // 3. 登录成功，保存用户信息 (存 Pinia 和 localStorage)
    userStore.setLoginInfo(res.data.token, res.data.user || { username: form.username })
    
    // 4. 登录成功提示
    alert('登录成功')
    
    // 5. 跳转首页
    router.push('/home')
    
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    isLoading.value = false // 无论成功失败，关闭 loading
  }
}

</script>

<style scoped>
/* 简单的居中样式，你可以自己修改为你们的 UI 风格 */
.login-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100vh;
  padding: 20px;
}
.login-form {
  width: 100%;
  max-width: 320px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.form-group {
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.form-group input {
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 4px;
}
.login-btn {
  padding: 12px;
  background-color: #3b82f6;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
.login-btn:disabled {
  background-color: #93c5fd;
  cursor: not-allowed;
}
.footer-links {
  text-align: center;
  margin-top: 10px;
  font-size: 14px;
  color: #666;
}
</style>