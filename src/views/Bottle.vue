<template>
  <div class="bottle-page">
    <header class="page-header">
      <h1 class="page-title">投递音瓶 💌</h1>
      <p class="page-subtitle">把此刻的心情装进瓶子，飘向一位有缘人</p>
      <router-link to="/receive" class="switch-link">去接收音瓶 →</router-link>
    </header>

    <section class="card">
      <!-- 心情文字 + 字数限制 -->
      <div class="field">
        <label class="field-label" for="bottle-content">想说的话</label>
        <textarea
          id="bottle-content"
          v-model="form.content"
          class="textarea"
          :maxlength="MAX_LEN"
          rows="5"
          placeholder="写下此刻的心情，最多 {{ MAX_LEN }} 字…"
        ></textarea>
        <div class="counter" :class="{ 'counter--full': remaining === 0 }">
          还能输入 {{ remaining }} 字
        </div>
      </div>

      <!-- 情绪标签（单选） -->
      <div class="field">
        <label class="field-label">情绪标签（单选）</label>
        <div class="tag-list">
          <button
            v-for="tag in emotionTags"
            :key="tag.id"
            type="button"
            class="tag"
            :class="{ 'tag--active': form.emotion === tag.id }"
            @click="toggleEmotion(tag.id)"
          >
            <span class="tag-emoji">{{ tag.emoji }}</span>
            <span>{{ tag.label }}</span>
          </button>
        </div>
      </div>

      <button
        type="button"
        class="btn-submit"
        :disabled="isSubmitting"
        @click="handleSubmit"
      >
        {{ isSubmitting ? '投递中…' : '投进大海' }}
      </button>
    </section>

    <HealingModal
      v-model="showHealing"
      title="音瓶已投进大海 🌊"
      :message="healingMessage"
      icon="💌"
      confirm-text="好，继续漂流"
    />
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { dropBottle } from '../api/bottle'
import { useUserStore } from '../stores/user'
import HealingModal from '../components/HealingModal.vue'

// 单条音瓶最多字数，产品定稿后可在这里改
const MAX_LEN = 200

const userStore = useUserStore()
const isSubmitting = ref(false)
const showHealing = ref(false)
const healingMessage = ref('')

// 情绪标签：单选，value 存 id，后端按字符串原样存储
const emotionTags = [
  { id: 'happy', label: '开心', emoji: '😄' },
  { id: 'sad', label: '难过', emoji: '😢' },
  { id: 'angry', label: '生气', emoji: '😠' },
  { id: 'anxious', label: '焦虑', emoji: '😰' },
  { id: 'calm', label: '平静', emoji: '😌' },
  { id: 'excited', label: '期待', emoji: '🤩' },
  { id: 'lonely', label: '孤独', emoji: '🥺' },
  { id: 'grateful', label: '感恩', emoji: '🙏' }
]

const form = reactive({
  content: '',
  emotion: ''
})

// 剩余可输入字数
const remaining = computed(() => MAX_LEN - form.content.length)

// 后端 /member3 接口是白名单，只按字符串 userId 区分，这里用登录信息兜底
const userId = computed(() => {
  const info = userStore.userInfo || {}
  return String(info.id ?? info.username ?? 'guest')
})

// 单选逻辑：点同一个取消，点另一个切换
function toggleEmotion(id) {
  form.emotion = form.emotion === id ? '' : id
}

async function handleSubmit() {
  const content = form.content.trim()
  if (!content) {
    alert('先写点想说的话吧～')
    return
  }
  if (!form.emotion) {
    alert('请选择一个情绪标签～')
    return
  }

  isSubmitting.value = true
  try {
    const res = await dropBottle({
      userId: userId.value,
      content,
      emotion: form.emotion
    })
    // 统一响应格式 { code, message, data }
    if (res.code === 200) {
      healingMessage.value = (res.message || '你的心事已随瓶子漂向远方～') + '\n愿它遇见一个愿意倾听的人 🌿'
      showHealing.value = true
      form.content = ''
      form.emotion = ''
    } else {
      alert(res.message || '投递失败，请稍后再试')
    }
  } catch (error) {
    console.error(error)
    alert('投递失败，请稍后再试')
  } finally {
    isSubmitting.value = false
  }
}
</script>

<style scoped>
/* 颜色一律用 var(--...)，禁止写死，见 src/styles/variables.css */
.bottle-page {
  min-height: 100vh;
  max-width: 480px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-4) 88px; /* 底部留白避免被 TabBar 挡住 */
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
.switch-link {
  display: inline-block;
  margin-top: var(--space-3);
  font-size: 14px;
  color: var(--color-primary);
  text-decoration: none;
}

.card {
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  box-shadow: var(--shadow-card);
}

.field {
  margin-bottom: var(--space-5);
}
.field-label {
  display: block;
  margin-bottom: var(--space-2);
  font-size: 14px;
  color: var(--color-text);
}

.textarea {
  width: 100%;
  padding: var(--space-3);
  border: 1px solid var(--color-primary-light);
  border-radius: var(--radius-md);
  font-size: 15px;
  line-height: 1.6;
  color: var(--color-text);
  background: var(--color-bg);
  outline: none;
  resize: vertical;
  box-sizing: border-box;
  transition: border-color 0.2s;
}
.textarea:focus {
  border-color: var(--color-primary);
}

.counter {
  margin-top: var(--space-2);
  text-align: right;
  font-size: 12px;
  color: var(--color-text-secondary);
}
.counter--full {
  color: var(--color-danger);
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-2);
}
.tag {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-2) var(--space-3);
  border: 1px solid var(--color-primary-light);
  border-radius: var(--radius-pill);
  background: var(--color-bg);
  color: var(--color-text);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}
.tag:hover {
  border-color: var(--color-primary);
}
.tag--active {
  background: var(--color-primary);
  border-color: var(--color-primary);
  color: var(--color-text-inverse);
}
.tag-emoji {
  font-size: 16px;
  line-height: 1;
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
