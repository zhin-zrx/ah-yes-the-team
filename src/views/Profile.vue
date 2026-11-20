<template>
  <div class="profile-page">
    <header class="page-header">
      <h1 class="page-title">个人资料 ⚙️</h1>
      <p class="page-subtitle">管理你的昵称、头像与登录密码</p>
    </header>

    <!-- 基本信息 -->
    <section class="card">
      <div class="field">
        <label class="field-label">用户名</label>
        <input class="input" :value="user.username" disabled />
      </div>
      <div class="field">
        <label class="field-label">昵称</label>
        <input v-model="form.nickname" class="input" maxlength="20" placeholder="给自己起个昵称" />
      </div>
      <div class="field">
        <label class="field-label">头像地址</label>
        <input v-model="form.avatarUrl" class="input" maxlength="255" placeholder="https://…（留空表示清空头像）" />
      </div>
      <button class="btn-submit" type="button" :disabled="savingProfile" @click="handleSaveProfile">
        {{ savingProfile ? '保存中…' : '保存资料' }}
      </button>
    </section>

    <!-- 修改密码 -->
    <section class="card">
      <h2 class="card-title">修改密码</h2>
      <div class="field">
        <label class="field-label">原密码</label>
        <input v-model="pwdForm.oldPassword" class="input" type="password" placeholder="请输入原密码" />
      </div>
      <div class="field">
        <label class="field-label">新密码（8-32 位）</label>
        <input v-model="pwdForm.newPassword" class="input" type="password" placeholder="请输入新密码" />
      </div>
      <div class="field">
        <label class="field-label">确认新密码</label>
        <input v-model="pwdForm.confirmPassword" class="input" type="password" placeholder="再次输入新密码" />
      </div>
      <button class="btn-submit" type="button" :disabled="savingPwd" @click="handleChangePassword">
        {{ savingPwd ? '提交中…' : '修改密码' }}
      </button>
    </section>

    <HealingModal v-model="showHealing" :title="healingTitle" :message="healingMessage" />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getCurrentUser } from '../api/auth'
import { updateProfile, changePassword } from '../api/user'
import HealingModal from '../components/HealingModal.vue'

const user = reactive({ username: '', nickname: '', avatarUrl: '' })
const form = reactive({ nickname: '', avatarUrl: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const savingProfile = ref(false)
const savingPwd = ref(false)
const showHealing = ref(false)
const healingTitle = ref('')
const healingMessage = ref('')

onMounted(async () => {
  try {
    const res = await getCurrentUser()
    if (res.code === 200 && res.data) {
      user.username = res.data.username || ''
      user.nickname = res.data.nickname || ''
      user.avatarUrl = res.data.avatarUrl || ''
      form.nickname = user.nickname
      form.avatarUrl = user.avatarUrl
    }
  } catch (error) {
    console.error(error)
  }
})

async function handleSaveProfile() {
  const nickname = form.nickname.trim()
  const avatarUrl = form.avatarUrl.trim()
  savingProfile.value = true
  try {
    // 昵称留空 = 不修改；头像留空 = 清空（与后端 UpdateProfileRequest 语义一致）
    const res = await updateProfile({
      nickname: nickname || null,
      avatarUrl
    })
    if (res.code === 200) {
      if (res.data) {
        user.nickname = res.data.nickname || ''
        user.avatarUrl = res.data.avatarUrl || ''
        form.nickname = user.nickname
        form.avatarUrl = user.avatarUrl
      }
      healingTitle.value = '资料已更新 ✨'
      healingMessage.value = '新的自己，也很好看 🌿'
      showHealing.value = true
    } else {
      alert(res.message || '保存失败，请稍后再试')
    }
  } catch (error) {
    console.error(error)
    alert('保存失败，请稍后再试')
  } finally {
    savingProfile.value = false
  }
}

async function handleChangePassword() {
  if (!pwdForm.oldPassword) return alert('请输入原密码')
  if (pwdForm.newPassword.length < 8 || pwdForm.newPassword.length > 32) return alert('新密码长度需为 8-32 位')
  if (pwdForm.newPassword !== pwdForm.confirmPassword) return alert('两次输入的新密码不一致')

  savingPwd.value = true
  try {
    const res = await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    if (res.code === 200) {
      healingTitle.value = '密码已修改 🔒'
      healingMessage.value = '下次登录记得用新密码哦'
      showHealing.value = true
      pwdForm.oldPassword = ''
      pwdForm.newPassword = ''
      pwdForm.confirmPassword = ''
    } else {
      alert(res.message || '修改失败，请稍后再试')
    }
  } catch (error) {
    console.error(error)
    alert('修改失败，请稍后再试')
  } finally {
    savingPwd.value = false
  }
}
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  max-width: 480px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-4) 88px;
  box-sizing: border-box;
}

.page-header {
  margin-bottom: var(--space-5);
}
.page-title {
  margin: 0 0 var(--space-2);
  font-size: 26px;
  color: var(--color-text);
}
.page-subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.card {
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  box-shadow: var(--shadow-card);
  margin-bottom: var(--space-5);
}
.card-title {
  margin: 0 0 var(--space-4);
  font-size: 18px;
  color: var(--color-text);
}

.field {
  margin-bottom: var(--space-4);
}
.field-label {
  display: block;
  margin-bottom: var(--space-2);
  font-size: 14px;
  color: var(--color-text);
}
.input {
  width: 100%;
  padding: var(--space-3);
  border: 1px solid var(--color-primary-light);
  border-radius: var(--radius-md);
  font-size: 15px;
  color: var(--color-text);
  background: var(--color-bg);
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s;
}
.input:focus {
  border-color: var(--color-primary);
}
.input:disabled {
  background: var(--color-bg-soft);
  color: var(--color-text-secondary);
}

.btn-submit {
  width: 100%;
  padding: var(--space-3);
  border: none;
  border-radius: var(--radius-md);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
}
.btn-submit:hover {
  background: var(--color-primary-dark);
}
.btn-submit:disabled {
  background: var(--color-primary-light);
  cursor: not-allowed;
}
</style>
