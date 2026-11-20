<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-deco" aria-hidden="true">🌱</div>
      <h2 class="title">开启心旅</h2>
      <p class="subtitle">创建一个属于你的情绪避风港</p>

      <form class="form-box" @submit.prevent="handleRegister">
        <div class="input-group">
          <label for="register-username">用户名</label>
          <input
            id="register-username"
            v-model="form.username"
            type="text"
            placeholder="字母开头，3-20 位字母、数字或下划线"
            autocomplete="username"
            required
          />
        </div>

        <div class="input-group">
          <label for="register-password">密码</label>
          <input
            id="register-password"
            v-model="form.password"
            type="password"
            placeholder="设置密码（8-32 位）"
            autocomplete="new-password"
            required
          />
        </div>

        <div class="input-group">
          <label for="register-confirm">确认密码</label>
          <input
            id="register-confirm"
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            autocomplete="new-password"
            required
          />
        </div>

        <p v-if="errorMessage" class="form-error" role="alert">{{ errorMessage }}</p>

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
import { register } from '../api/auth'

const router = useRouter()
const isLoading = ref(false)
const errorMessage = ref('')

// 与后端 RegisterRequest 的规则保持一致：
// 字母开头，3-20 位字母、数字或下划线；密码 8-32 位
const USERNAME_PATTERN = /^[a-zA-Z][a-zA-Z0-9_]{2,19}$/

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

async function handleRegister() {
  errorMessage.value = ''

  const username = form.username.trim()
  if (!USERNAME_PATTERN.test(username)) {
    errorMessage.value = '用户名需以字母开头，由 3-20 位字母、数字或下划线组成'
    return
  }
  if (form.password.length < 8 || form.password.length > 32) {
    errorMessage.value = '密码长度需为 8-32 个字符'
    return
  }
  if (form.password !== form.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致'
    return
  }

  isLoading.value = true
  try {
    // confirmPassword 只用于前端校验，不提交给后端
    const res = await register({ username, password: form.password })
    if (res.code !== 200) {
      errorMessage.value = res.message || '注册失败，请稍后再试'
      return
    }

    // 注册成功回到登录页，并带上用户名和成功提示
    router.push({ path: '/login', query: { username, registered: '1' } })
  } catch (error) {
    // 用户名已存在是 409，参数不符是 400，文案都在 response.data.message
    errorMessage.value =
      error.response?.data?.message || '注册失败，请检查网络后再试'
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
    radial-gradient(circle at 82% 10%, rgba(255, 216, 194, 0.7), transparent 45%),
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

.form-error {
  margin: 0 0 var(--space-3);
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-sm);
  background: rgba(233, 128, 116, 0.14);
  color: var(--color-danger);
  font-size: 13px;
  line-height: 1.5;
  text-align: center;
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
