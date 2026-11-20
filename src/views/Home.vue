<template>
  <div class="home-page">
    <header class="hero">
      <div class="hero-top">
        <div class="avatar" aria-hidden="true">
          <img v-if="avatarUrl" :src="avatarUrl" alt="" class="avatar-img" />
          <template v-else>{{ avatarLetter }}</template>
        </div>
        <div class="hero-text">
          <p class="eyebrow">{{ dateLabel }}</p>
          <h1 class="greeting">{{ greeting }}，{{ displayName }}</h1>
        </div>
        <button type="button" class="logout" @click="handleLogout">退出</button>
      </div>
      <p class="subtitle">今天也来和自己待一会儿吧</p>
    </header>

    <!-- 今日心情：有打卡就展示，没有就给一个打卡入口 -->
    <section class="today-card" :class="{ 'today-card--done': todayEmotion }">
      <div class="today-emoji">{{ todayEmotion ? todayEmotion.emoji : '🌤️' }}</div>
      <div class="today-body">
        <template v-if="todayEmotion">
          <p class="today-title">今天的心情：{{ todayEmotion.label }}</p>
          <p class="today-text">
            {{ todayRecord.content || '只贴了一张心情贴纸，没有留下文字。' }}
          </p>
        </template>
        <template v-else>
          <p class="today-title">今天还没有打卡</p>
          <p class="today-text">花十秒钟，把此刻的心情贴进日历吧</p>
        </template>
      </div>
      <router-link
        :to="todayEmotion ? '/report' : '/checkin'"
        class="today-link"
        :class="{ 'today-link--primary': !todayEmotion }"
      >
        {{ todayEmotion ? '看周报 →' : '去打卡 →' }}
      </router-link>
    </section>

    <!-- 本周概览 -->
    <section class="week-card">
      <div class="week-head">
        <span class="week-title">本周情绪</span>
        <router-link to="/report" class="week-link">查看周报 →</router-link>
      </div>
      <div class="week-stats">
        <div class="week-stat">
          <strong>{{ weekDaysCount }}</strong>
          <span>天打卡</span>
        </div>
        <div class="week-stat">
          <strong>{{ weekEmotion ? weekEmotion.emoji : '🌱' }}</strong>
          <span>{{ weekEmotion ? `主导 · ${weekEmotion.name}` : '还没有记录' }}</span>
        </div>
        <div class="week-stat">
          <strong>{{ weekTotal }}</strong>
          <span>次记录</span>
        </div>
      </div>
    </section>

    <!-- 功能入口：覆盖当前所有子页面 -->
    <section class="quick-grid">
      <router-link to="/checkin" class="quick-card">
        <span class="quick-icon">📅</span>
        <span class="quick-title">情绪打卡</span>
        <span class="quick-desc">撕一张贴纸</span>
      </router-link>
      <router-link to="/bottle" class="quick-card">
        <span class="quick-icon">💌</span>
        <span class="quick-title">漂流音瓶</span>
        <span class="quick-desc">写下心情，漂向有缘人</span>
      </router-link>
      <router-link to="/receive" class="quick-card">
        <span class="quick-icon">🌊</span>
        <span class="quick-title">接收音瓶</span>
        <span class="quick-desc">捞起陌生人的心事</span>
      </router-link>
      <router-link to="/report" class="quick-card">
        <span class="quick-icon">📈</span>
        <span class="quick-title">情绪周报</span>
        <span class="quick-desc">看看本周情绪分布</span>
      </router-link>
      <router-link to="/review" class="quick-card">
        <span class="quick-icon">🧭</span>
        <span class="quick-title">打卡足迹</span>
        <span class="quick-desc">按时间收藏心情</span>
      </router-link>
      <router-link to="/replies" class="quick-card">
        <span class="quick-icon">💬</span>
        <span class="quick-title">我的回复</span>
        <span class="quick-desc">查看收到的暖心回复</span>
      </router-link>
      <router-link to="/profile" class="quick-card quick-card--wide">
        <span class="quick-icon">⚙️</span>
        <span class="quick-title">个人资料</span>
        <span class="quick-desc">昵称、头像与密码</span>
      </router-link>
    </section>

    <p class="quote">“安放你的每一种情绪，也接住别人的。” 🌿</p>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getEmotion } from '../utils/emotions'
import { currentUserId } from '../utils/user'
import {
  getWeekDays,
  loadCheckins,
  loadRemoteCheckins,
  summarizeByEmotion,
  toDateKey
} from '../utils/checkin'

const router = useRouter()
const userStore = useUserStore()

// 先读本地缓存保证首屏不空，再拉后端同步一次
const records = ref(loadCheckins(currentUserId()))

onMounted(async () => {
  try {
    records.value = await loadRemoteCheckins(currentUserId())
  } catch (error) {
    console.warn('首页拉取打卡记录失败，先用本地缓存：', error)
  }
})

const todayRecord = computed(() =>
  records.value.find(item => item.date === toDateKey())
)
const todayEmotion = computed(() =>
  todayRecord.value ? getEmotion(todayRecord.value.emotion) : null
)

const displayName = computed(
  () => userStore.userInfo?.nickname || userStore.userInfo?.username || '朋友'
)
const avatarLetter = computed(() => String(displayName.value).charAt(0))
const avatarUrl = computed(() => userStore.userInfo?.avatarUrl || '')

// 本周概览：打卡天数 / 主导情绪 / 记录次数
const weekKeys = getWeekDays().map(day => day.key)
const weekRecords = computed(() =>
  records.value.filter(item => weekKeys.includes(item.date))
)
const weekDaysCount = computed(
  () => new Set(weekRecords.value.map(item => item.date)).size
)
const weekTotal = computed(() => weekRecords.value.length)
const weekEmotion = computed(() =>
  weekTotal.value ? summarizeByEmotion(weekRecords.value)[0] : null
)

const now = new Date()
const weekNames = ['日', '一', '二', '三', '四', '五', '六']
const dateLabel = `${now.getMonth() + 1}月${now.getDate()}日 · 星期${weekNames[now.getDay()]}`

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '早上好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
/* 颜色/圆角/阴影统一走 src/styles/variables.css 的主题变量 */
.home-page {
  min-height: 100vh;
  max-width: 480px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-4) 96px; /* 底部留白避开 TabBar */
  box-sizing: border-box;
}

.hero {
  margin-bottom: var(--space-5);
}
.hero-top {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}
.avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  flex-shrink: 0;
  border-radius: 50%;
  overflow: hidden;
  background: var(--color-primary-light);
  color: var(--color-primary-dark);
  font-size: 20px;
  font-weight: 700;
}
.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.hero-text {
  flex: 1;
  min-width: 0;
}
.eyebrow {
  margin: 0 0 2px;
  font-size: 11px;
  letter-spacing: 1.5px;
  color: var(--color-text-secondary);
}
.greeting {
  margin: 0;
  font-size: 22px;
  color: var(--color-text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.logout {
  flex-shrink: 0;
  padding: var(--space-1) var(--space-2);
  border: 1px solid var(--color-primary-light);
  border-radius: var(--radius-pill);
  background: transparent;
  color: var(--color-text-secondary);
  font-family: inherit;
  font-size: 11px;
  cursor: pointer;
}
.subtitle {
  margin: var(--space-2) 0 0;
  font-size: 14px;
  color: var(--color-text-secondary);
}

/* ---------- 今日心情 ---------- */
.today-card {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
  padding: var(--space-4);
  background: var(--color-bg-elevated);
  border: 1px dashed var(--color-primary-light);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}
.today-card--done {
  border-style: solid;
  background:
    radial-gradient(circle at 12% 20%, rgba(255, 216, 194, 0.55), transparent 45%),
    var(--color-bg-elevated);
}
.today-emoji {
  font-size: 40px;
  line-height: 1;
  flex-shrink: 0;
}
.today-body {
  flex: 1;
  min-width: 0;
}
.today-title {
  margin: 0 0 2px;
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text);
}
.today-text {
  margin: 0;
  font-size: 12px;
  line-height: 1.6;
  color: var(--color-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.today-link {
  flex-shrink: 0;
  font-size: 12px;
  color: var(--color-primary-dark);
  text-decoration: none;
}
.today-link--primary {
  padding: var(--space-1) var(--space-3);
  border-radius: var(--radius-pill);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  box-shadow: var(--shadow-soft);
}

/* ---------- 本周概览 ---------- */
.week-card {
  margin-bottom: var(--space-4);
  padding: var(--space-4);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}
.week-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: var(--space-3);
}
.week-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text);
}
.week-link {
  font-size: 11px;
  color: var(--color-primary-dark);
  text-decoration: none;
}
.week-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-2);
  text-align: center;
}
.week-stat {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: var(--space-2) var(--space-1);
  border-radius: var(--radius-sm);
  background: var(--color-bg-soft);
}
.week-stat strong {
  font-size: 20px;
  line-height: 1.2;
  color: var(--color-primary-dark);
}
.week-stat span {
  font-size: 10px;
  color: var(--color-text-secondary);
}

/* ---------- 功能入口 ---------- */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-3);
}
.quick-card {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: var(--space-4);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  text-decoration: none;
  transition: transform 0.2s, box-shadow 0.2s;
}
.quick-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-soft);
}
.quick-card--wide {
  grid-column: span 2;
}
.quick-icon {
  margin-bottom: var(--space-1);
  font-size: 26px;
  line-height: 1;
}
.quick-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text);
}
.quick-desc {
  font-size: 11px;
  color: var(--color-text-secondary);
}

.quote {
  margin: var(--space-5) 0 0;
  text-align: center;
  font-size: 12px;
  color: var(--color-text-secondary);
}
</style>
