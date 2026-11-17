<template>
  <div class="receive-page">
    <header class="page-header">
      <h1 class="page-title">接收音瓶 🌊</h1>
      <p class="page-subtitle">捞起一个漂流瓶，倾听陌生人的心事</p>
      <router-link to="/bottle" class="switch-link">去投递音瓶 →</router-link>
    </header>

    <!-- 空状态：还没捞到音瓶 -->
    <section v-if="!bottle && !isDrawing" class="empty">
      <div class="empty-emoji">🫙</div>
      <p class="empty-text">海面上漂着许多心事，捞一个看看吧</p>
      <button type="button" class="btn-draw" @click="handleDraw">捞一个音瓶</button>
    </section>

    <!-- 打捞中 -->
    <section v-else-if="isDrawing" class="empty">
      <div class="empty-emoji">🌊</div>
      <p class="empty-text">正在打捞…</p>
    </section>

    <!-- 已捞到音瓶 -->
    <section v-else class="card">
      <div class="bottle-meta">
        <span class="emotion-tag">
          <span class="tag-emoji">{{ bottleEmotion.emoji }}</span>
          {{ bottleEmotion.label }}
        </span>
        <span class="bottle-note">来自一位陌生人</span>
      </div>

      <p class="bottle-content">{{ bottle.content }}</p>

      <!-- 四个预制回复按钮 -->
      <div class="reply-area">
        <label class="reply-label">回一句暖心话（预制回复）</label>
        <div class="reply-list">
          <button
            v-for="reply in presetReplies"
            :key="reply.id"
            type="button"
            class="reply-btn"
            :disabled="isReplying"
            @click="handleReply(reply)"
          >
            <span class="reply-emoji">{{ reply.emoji }}</span>
            <span>{{ reply.text }}</span>
          </button>
        </div>
      </div>

      <button type="button" class="btn-again" :disabled="isDrawing" @click="handleDraw">
        再捞一个 →
      </button>
    </section>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { drawBottle, replyBottle } from '../api/receive'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const isDrawing = ref(false)
const isReplying = ref(false)
const bottle = ref(null)

// 情绪标签展示映射：与投递页的 8 个标签保持一致（id → 文案），
// 另加 reply 用于展示「回信」型音瓶。
const emotionMap = {
  happy: { label: '开心', emoji: '😄' },
  sad: { label: '难过', emoji: '😢' },
  angry: { label: '生气', emoji: '😠' },
  anxious: { label: '焦虑', emoji: '😰' },
  calm: { label: '平静', emoji: '😌' },
  excited: { label: '期待', emoji: '🤩' },
  lonely: { label: '孤独', emoji: '🥺' },
  grateful: { label: '感恩', emoji: '🙏' },
  reply: { label: '回信', emoji: '💌' }
}

// 四个预制回复按钮（预制内容 + 表情）
const presetReplies = [
  { id: 'hug', emoji: '🤗', text: '抱抱你，会好起来的' },
  { id: 'understand', emoji: '💛', text: '我懂你，你不是一个人' },
  { id: 'cheer', emoji: '✨', text: '你已经做得很棒啦，加油' },
  { id: 'listen', emoji: '🌿', text: '谢谢你愿意说出来，我在听' }
]

// 后端 /member3 接口是白名单，只按字符串 userId 区分，这里用登录信息兜底
const userId = computed(() => {
  const info = userStore.userInfo || {}
  return String(info.id ?? info.username ?? 'guest')
})

// 把收到的音瓶 emotion id 映射成展示文案，未知 id 兜底为「心情」
const bottleEmotion = computed(() => {
  return emotionMap[bottle.value?.emotion] || { label: bottle.value?.emotion || '心情', emoji: '💌' }
})

async function handleDraw() {
  isDrawing.value = true
  try {
    const res = await drawBottle(userId.value)
    // 统一响应格式 { code, message, data }
    if (res.code === 200) {
      bottle.value = res.data
    } else {
      bottle.value = null
      alert(res.message || '暂时没有可以捞的音瓶')
    }
  } catch (error) {
    console.error(error)
    bottle.value = null
    alert('捞取失败，请稍后再试')
  } finally {
    isDrawing.value = false
  }
}

async function handleReply(reply) {
  isReplying.value = true
  try {
    const res = await replyBottle({
      userId: userId.value,
      content: reply.text,
      emotion: 'reply',
      replyTo: bottle.value?.id || null
    })
    if (res.code === 200) {
      alert('已回投，谢谢你传递温暖 🌱')
      bottle.value = null // 回投后回到空状态，可继续捞
    } else {
      alert(res.message || '回投失败，请稍后再试')
    }
  } catch (error) {
    console.error(error)
    alert('回投失败，请稍后再试')
  } finally {
    isReplying.value = false
  }
}
</script>

<style scoped>
/* 颜色一律用 var(--...)，禁止写死，见 src/styles/variables.css */
.receive-page {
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

.empty {
  padding: var(--space-6) var(--space-4);
  text-align: center;
}
.empty-emoji {
  font-size: 48px;
  margin-bottom: var(--space-4);
}
.empty-text {
  margin-bottom: var(--space-5);
  color: var(--color-text-secondary);
  font-size: 14px;
}
.btn-draw {
  padding: var(--space-3) var(--space-6);
  border: none;
  border-radius: var(--radius-pill);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
}
.btn-draw:hover {
  background: var(--color-primary-dark);
}

.card {
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  box-shadow: var(--shadow-card);
}

.bottle-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-4);
}
.emotion-tag {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-1) var(--space-3);
  border-radius: var(--radius-pill);
  background: var(--color-primary-light);
  color: var(--color-text);
  font-size: 14px;
}
.tag-emoji {
  font-size: 16px;
  line-height: 1;
}
.bottle-note {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.bottle-content {
  margin: 0 0 var(--space-5);
  font-size: 16px;
  line-height: 1.7;
  color: var(--color-text);
  white-space: pre-wrap; /* 保留换行 */
  word-break: break-word;
}

.reply-area {
  margin-bottom: var(--space-5);
}
.reply-label {
  display: block;
  margin-bottom: var(--space-3);
  font-size: 14px;
  color: var(--color-text-secondary);
}
.reply-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-2);
}
.reply-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-3);
  border: 1px solid var(--color-primary-light);
  border-radius: var(--radius-md);
  background: var(--color-bg);
  color: var(--color-text);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}
.reply-btn:hover {
  border-color: var(--color-primary);
  background: var(--color-bg-soft);
}
.reply-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.reply-emoji {
  font-size: 22px;
  line-height: 1;
}

.btn-again {
  width: 100%;
  padding: var(--space-3);
  border: 1px solid var(--color-primary);
  border-radius: var(--radius-md);
  background: transparent;
  color: var(--color-primary);
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s;
}
.btn-again:hover {
  background: var(--color-primary-light);
}
.btn-again:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
