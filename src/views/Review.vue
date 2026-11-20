<template>
  <div class="review-page">
    <header class="page-header">
      <p class="eyebrow">MY EMOTION ARCHIVE</p>
      <h1 class="page-title">打卡足迹</h1>
      <p class="page-subtitle">按时间倒序，收藏你贴过的每一张心情</p>
    </header>

    <section v-if="!records.length" class="empty-state">
      <div class="empty-emoji">🫧</div>
      <p class="empty-text">还没有打卡记录</p>
      <router-link to="/checkin" class="empty-link">去贴一张心情贴纸 →</router-link>
    </section>

    <section v-else class="timeline">
      <article v-for="item in records" :key="item.date" class="entry">
        <div class="entry-date">
          <span class="entry-day">{{ item.day }}</span>
          <span class="entry-month">{{ item.monthLabel }}</span>
        </div>

        <div class="entry-card" :style="{ '--mood-color': item.color }">
          <div class="entry-head">
            <span class="entry-emoji">{{ item.emoji }}</span>
            <span class="entry-mood">{{ item.label }}</span>
            <span v-if="item.isToday" class="entry-badge">今天</span>
          </div>
          <p class="entry-content">
            {{ item.content || '这天只贴了一张贴纸，没有留下文字。' }}
          </p>
        </div>
      </article>
    </section>

    <p v-if="records.length" class="footnote">共 {{ records.length }} 条记录</p>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getEmotion } from '../utils/emotions'
import { loadCheckins, loadRemoteCheckins, toDateKey } from '../utils/checkin'
import { currentUserId } from '../utils/user'

const userId = computed(() => currentUserId())

const todayKey = toDateKey()

// 数据源：成员 3 的后端 GET /api/checkin/list，失败时退回本地缓存
const rawRecords = ref(loadCheckins(userId.value))

onMounted(async () => {
  try {
    rawRecords.value = await loadRemoteCheckins(userId.value)
  } catch (error) {
    console.warn('拉取打卡记录失败，先用本地缓存：', error)
  }
})

const records = computed(() =>
  rawRecords.value
    .slice()
    .sort((a, b) => b.date.localeCompare(a.date))
    .map(item => {
      const [, month, day] = item.date.split('-')
      const emotion = getEmotion(item.emotion)
      return {
        ...item,
        day: Number(day),
        monthLabel: `${Number(month)}月`,
        label: emotion.label,
        emoji: emotion.emoji,
        color: emotion.color,
        isToday: item.date === todayKey
      }
    })
)
</script>

<style scoped>
/* 颜色/圆角/阴影统一走 src/styles/variables.css 的主题变量 */
.review-page {
  min-height: 100vh;
  max-width: 480px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-4) 96px; /* 底部留白避开 TabBar */
  box-sizing: border-box;
}

.page-header {
  margin-bottom: var(--space-5);
  text-align: center;
}
.eyebrow {
  margin: 0 0 var(--space-1);
  font-size: 12px;
  letter-spacing: 2px;
  color: var(--color-text-secondary);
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

.empty-state {
  padding: var(--space-6) var(--space-4);
  text-align: center;
}
.empty-emoji {
  font-size: 44px;
  margin-bottom: var(--space-3);
}
.empty-text {
  margin: 0 0 var(--space-4);
  font-size: 14px;
  color: var(--color-text-secondary);
}
.empty-link {
  display: inline-block;
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-pill);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  font-size: 14px;
  text-decoration: none;
  box-shadow: var(--shadow-soft);
}

/* ---------- 时间线 ---------- */
.timeline {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}
/* 左侧竖向虚线 */
.timeline::before {
  content: '';
  position: absolute;
  top: 8px;
  bottom: 8px;
  left: 27px;
  border-left: 1.5px dashed var(--color-primary-light);
}
.entry {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: var(--space-3);
}
.entry-date {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 54px;
  min-height: 54px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--color-bg-elevated);
  border: 1.5px solid var(--color-primary-light);
  box-shadow: var(--shadow-card);
}
.entry-day {
  font-size: 18px;
  font-weight: 700;
  line-height: 1;
  color: var(--color-primary-dark);
}
.entry-month {
  margin-top: 2px;
  font-size: 10px;
  color: var(--color-text-secondary);
}

.entry-card {
  flex: 1;
  min-width: 0;
  padding: var(--space-3) var(--space-4);
  background: var(--color-bg-elevated);
  border-left: 4px solid var(--mood-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}
.entry-head {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-1);
}
.entry-emoji {
  font-size: 20px;
  line-height: 1;
}
.entry-mood {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text);
}
.entry-badge {
  margin-left: auto;
  padding: 1px var(--space-2);
  border-radius: var(--radius-pill);
  background: var(--color-bg-soft);
  font-size: 10px;
  color: var(--color-primary-dark);
}
.entry-content {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
  color: var(--color-text-secondary);
  word-break: break-word;
}

.footnote {
  margin-top: var(--space-5);
  text-align: center;
  font-size: 11px;
  color: var(--color-text-secondary);
}
</style>
