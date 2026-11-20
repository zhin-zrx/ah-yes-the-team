<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-deco" aria-hidden="true">🌿</div>
      <h2 class="title">欢迎回来</h2>
      <p class="subtitle">在这里，安放你的每一种情绪</p>

      <form class="form-box" @submit.prevent="handleLogin">
        <div class="input-group">
          <label for="login-username">用户名</label>
          <input
            id="login-username"
            v-model="form.username"
            type="text"
            placeholder="请输入用户名"
            autocomplete="username"
            required
          />
        </div>

        <div class="input-group">
          <label for="login-password">密码</label>
          <input
            id="login-password"
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            autocomplete="current-password"
            required
          />
        </div>

        <p v-if="noticeMessage" class="form-notice" role="status">{{ noticeMessage }}</p>
        <p v-if="errorMessage" class="form-error" role="alert">{{ errorMessage }}</p>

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
import { useRoute, useRouter } from 'vue-router'
import { login } from '../api/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isLoading = ref(false)
const errorMessage = ref('')
// 注册成功后跳回登录页时带过来的提示
const noticeMessage = ref(route.query.registered ? '注册成功，请登录' : '')

const form = reactive({
  // 注册成功会带上用户名，省得再输一遍
  username: String(route.query.username || ''),
  password: ''
})

async function handleLogin() {
  errorMessage.value = ''
  noticeMessage.value = ''

  const username = form.username.trim()
  const password = form.password
  if (!username || !password) {
    errorMessage.value = '请填写用户名和密码'
    return
  }

  isLoading.value = true
  try {
    const res = await login({ username, password })
    if (res.code !== 200) {
      errorMessage.value = res.message || '登录失败，请稍后再试'
      return
    }

    const token = res.data?.token
    if (!token) {
      errorMessage.value = '登录响应异常，请稍后再试'
      return
    }

    // 后端 LoginVO: { token, tokenType, expiresIn, user }
    userStore.setLoginInfo(token, res.data.user || { username })
    router.push('/home')
  } catch (error) {
    // 账号密码错误是 401，后端把友好文案放在 response.data.message
    errorMessage.value =
      error.response?.data?.message || '登录失败，请检查网络后再试'
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
/* 颜色/圆角/阴影统一走 src/styles/variables.css 的主题变量 */
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-4);
  box-sizing: border-box;
  background:
    radial-gradient(circle at 18% 12%, rgba(255, 216, 194, 0.7), transparent 45%),
    linear-gradient(160deg, var(--color-bg) 0%, var(--color-bg-soft) 60%, var(--color-primary-light) 100%);
}

.auth-card {
  width: 100%;
  max-width: 400px;
  padding: var(--space-6);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  box-sizing: border-box;
}

.auth-deco {
  margin-bottom: var(--space-2);
  font-size: 40px;
  line-height: 1;
  text-align: center;
}

.title {
  margin: 0 0 var(--space-1);
  font-size: 24px;
  text-align: center;
  color: var(--color-text);
}

.subtitle {
  margin: 0 0 var(--space-5);
  font-size: 14px;
  text-align: center;
  color: var(--color-text-secondary);
}

.input-group {
  margin-bottom: var(--space-4);
}

.input-group label {
  display: block;
  margin-bottom: var(--space-1);
  font-size: 14px;
  color: var(--color-text);
}

.input-group input {
  width: 100%;
  padding: var(--space-3);
  border: 1px solid var(--color-primary-light);
  border-radius: var(--radius-sm);
  background: var(--color-bg);
  color: var(--color-text);
  font-family: inherit;
  font-size: 14px;
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

.input-group input:focus {
  border-color: var(--color-primary);
}

.form-notice,
.form-error {
  margin: 0 0 var(--space-3);
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-sm);
  font-size: 13px;
  line-height: 1.5;
  text-align: center;
}

.form-notice {
  background: rgba(127, 183, 126, 0.14);
  color: var(--color-success);
}

.form-error {
  background: rgba(233, 128, 116, 0.14);
  color: var(--color-danger);
}

.btn-primary {
  width: 100%;
  margin-top: var(--space-1);
  padding: var(--space-3);
  border: none;
  border-radius: var(--radius-pill);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  font-family: inherit;
  font-size: 16px;
  letter-spacing: 1px;
  cursor: pointer;
  box-shadow: var(--shadow-soft);
  transition: background 0.2s;
}

.btn-primary:hover:not(:disabled) {
  background: var(--color-primary-dark);
}

.btn-primary:disabled {
  background: var(--color-primary-light);
  box-shadow: none;
  cursor: not-allowed;
}

.footer-link {
  margin-top: var(--space-4);
  font-size: 14px;
  text-align: center;
  color: var(--color-text-secondary);
}

.footer-link a {
  color: var(--color-primary-dark);
  font-weight: 600;
  text-decoration: none;
}
</style>
