<template>
  <div class="replies-page">
    <header class="page-header">
      <h1 class="page-title">我的回复 💬</h1>
      <p class="page-subtitle">你投递的音瓶收到的暖心回复</p>
    </header>

    <section v-if="loading" class="empty">
      <div class="empty-emoji">🌊</div>
      <p class="empty-text">正在加载…</p>
    </section>

    <section v-else-if="replies.length === 0" class="empty">
      <div class="empty-emoji">🫙</div>
      <p class="empty-text">还没有收到回复，去投递一个音瓶吧</p>
      <router-link to="/bottle" class="link">去投递音瓶 →</router-link>
    </section>

    <section v-else class="reply-list">
      <div v-for="item in replies" :key="item.bottleId + '-' + item.createdAt" class="card reply-item">
        <p class="reply-content">{{ item.content }}</p>
        <span class="reply-time">{{ formatTime(item.createdAt) }}</span>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { listMyReplies } from '../api/bottle'

const loading = ref(false)
const replies = ref([])

// LocalDateTime 形如 2026-11-20T15:30:00，取到分钟即可
function formatTime(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 16)
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await listMyReplies()
    if (res.code === 200) {
      replies.value = res.data || []
    } else {
      alert(res.message || '获取回复失败')
    }
  } catch (error) {
    console.error(error)
    alert(error.response?.data?.message || '获取回复失败，请稍后再试')
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.replies-page {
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

.empty {
  padding: var(--space-6) var(--space-4);
  text-align: center;
}
.empty-emoji {
  font-size: 48px;
  margin-bottom: var(--space-4);
}
.empty-text {
  margin-bottom: var(--space-4);
  color: var(--color-text-secondary);
  font-size: 14px;
}
.link {
  color: var(--color-primary);
  text-decoration: none;
  font-size: 14px;
}

.reply-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}
.card {
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  box-shadow: var(--shadow-card);
}
.reply-content {
  margin: 0 0 var(--space-3);
  font-size: 16px;
  line-height: 1.7;
  color: var(--color-text);
  white-space: pre-wrap;
  word-break: break-word;
}
.reply-time {
  font-size: 12px;
  color: var(--color-text-secondary);
}
</style>
