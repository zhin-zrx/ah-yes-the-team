<template>
  <div class="checkin-page">
    <header class="page-header">
      <p class="eyebrow">{{ todayLabel }}</p>
      <h1 class="page-title">今天的心情是？</h1>
      <p class="page-subtitle">撕一张贴纸，贴进今天的格子</p>
    </header>

    <!-- 日历拼贴：本周 7 天，打过卡的日子贴着自己的情绪贴纸 -->
    <section class="calendar-card">
      <div class="calendar-top">
        <span class="calendar-month">{{ monthLabel }}</span>
        <span class="calendar-hint">本周情绪拼贴</span>
      </div>
      <div class="week-row">
        <div
          v-for="(day, index) in weekDays"
          :key="day.key"
          class="day-cell"
          :class="{ 'is-today': day.isToday, 'has-record': day.emotion }"
        >
          <span class="week-label">{{ day.weekLabel }}</span>
          <span class="day-num">{{ day.dayNum }}</span>
          <span
            v-if="day.emotion"
            class="day-sticker"
            :style="{ transform: `rotate(${index % 2 ? 5 : -5}deg)` }"
          >{{ day.emotion.emoji }}</span>
          <span v-else class="day-sticker day-sticker--empty">·</span>
        </div>
      </div>
    </section>

    <!-- 贴纸页：单选一张情绪贴纸 -->
    <section class="sticker-sheet">
      <div class="sheet-head">
        <span class="sheet-title">挑一张贴纸</span>
        <span class="sheet-note">单选</span>
      </div>
      <div class="sticker-grid">
        <button
          v-for="(emotion, index) in emotions"
          :key="emotion.id"
          type="button"
          class="sticker"
          :class="{ 'sticker--active': selectedEmotion === emotion.id }"
          :style="{ '--tilt': `${tilts[index]}deg` }"
          :aria-pressed="selectedEmotion === emotion.id"
          :disabled="checkedToday || isSubmitting"
          @click="selectEmotion(emotion.id)"
        >
          <span class="sticker-emoji">{{ emotion.emoji }}</span>
          <span class="sticker-name">{{ emotion.label }}</span>
        </button>
      </div>
    </section>

    <!-- 便签：选填一句话 -->
    <section class="note-card">
      <label class="note-label" for="checkin-note">给今天留句话（选填）</label>
      <textarea
        id="checkin-note"
        v-model="content"
        class="textarea"
        :maxlength="MAX_LEN"
        rows="3"
        placeholder="今天发生了什么？"
        :disabled="checkedToday || isSubmitting"
      ></textarea>
      <div class="counter">{{ content.length }} / {{ MAX_LEN }}</div>
    </section>

    <button
      type="button"
      class="btn-submit"
      :disabled="checkedToday || isSubmitting"
      @click="handleSubmit"
    >
      {{ submitText }}
    </button>

    <p v-if="checkedToday" class="done-tip">今天已经贴好啦，明天再来 ✨</p>

    <transition name="toast">
      <div v-if="toast" class="toast">{{ toast }}</div>
    </transition>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { submitCheckin } from '../api/checkin'
import { EMOTIONS, getEmotion } from '../utils/emotions'
import { currentUserId } from '../utils/user'
import {
  getWeekDays,
  loadCheckins,
  loadRemoteCheckins,
  saveCheckin,
  toDateKey
} from '../utils/checkin'

const MAX_LEN = 120

// 登录用户 id 优先，登录接口未返回 user 时从 token 的 sub 兜底
const userId = computed(() => currentUserId())

const emotions = EMOTIONS
// 每张贴纸固定一个倾斜角，拼贴感更自然
const tilts = [-4, 3, -2, 5, 2, -3, 4, -2]

const selectedEmotion = ref('')
const content = ref('')
const isSubmitting = ref(false)
const history = ref(loadCheckins(userId.value))

// 进页面先拉成员 3 的打卡列表；接口不可用时继续用本地缓存，页面不白屏
onMounted(async () => {
  try {
    history.value = await loadRemoteCheckins(userId.value)
  } catch (error) {
    console.warn('拉取打卡记录失败，先用本地缓存：', error)
  }
})

const now = new Date()
const weekNames = ['日', '一', '二', '三', '四', '五', '六']
const todayLabel = `${now.getMonth() + 1}月${now.getDate()}日 · 星期${weekNames[now.getDay()]}`
const monthLabel = `${now.getFullYear()}年${now.getMonth() + 1}月`

const checkedToday = computed(() => history.value.some(item => item.date === toDateKey()))

const submitText = computed(() => {
  if (checkedToday.value) return '今天已打卡'
  if (isSubmitting.value) return '贴纸贴上去中…'
  return '贴进今天'
})

// 把打卡记录铺到本周格子上；今天选中贴纸但还没提交时先预览
const weekDays = computed(() => {
  const records = new Map(history.value.map(item => [item.date, item]))
  return getWeekDays().map(day => {
    const record = records.get(day.key)
    if (record) {
      return { ...day, emotion: getEmotion(record.emotion) }
    }
    const preview =
      day.isToday && selectedEmotion.value ? getEmotion(selectedEmotion.value) : null
    return { ...day, emotion: preview }
  })
})

let toastTimer = null
function showToast(message) {
  toast.value = message
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => {
    toast.value = ''
  }, 2200)
}
const toast = ref('')

onBeforeUnmount(() => clearTimeout(toastTimer))

function selectEmotion(id) {
  if (checkedToday.value || isSubmitting.value) return
  selectedEmotion.value = selectedEmotion.value === id ? '' : id
}

async function handleSubmit() {
  if (checkedToday.value || isSubmitting.value) return
  if (!selectedEmotion.value) {
    showToast('先挑一张心情贴纸吧～')
    return
  }

  isSubmitting.value = true
  try {
    // 字段与后端 CheckInRequest 对齐：emotion 情绪标签 id，content 必填文字
    // 身份由 token 解析，不再传 userId；后端也做了当天防重
    const contentText = content.value.trim() || '今天只贴了一张心情贴纸'
    const res = await submitCheckin({
      emotion: selectedEmotion.value,
      content: contentText
    })

    if (res.code !== 200) {
      showToast(res.message || '打卡失败，请稍后再试')
      return
    }

    // 本地缓存同步一份，周报/足迹页断网时也能用；服务端仍是权威数据
    history.value = saveCheckin(userId.value, {
      date: toDateKey(),
      emotion: selectedEmotion.value,
      content: contentText,
      createdAt: new Date().toISOString()
    })

    selectedEmotion.value = ''
    content.value = ''
    showToast('今天的心情已经贴好啦 ✨')
  } catch (error) {
    console.error('打卡接口报错：', error)
    // 重复打卡等业务错误后端会返回 400 + 提示文案，优先展示服务端消息
    showToast(error.response?.data?.message || '打卡失败，请检查网络后再试')
  } finally {
    isSubmitting.value = false
  }
}
</script>

<style scoped>
/* 颜色/圆角/阴影统一走 src/styles/variables.css 的主题变量 */
.checkin-page {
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

/* ---------- 日历拼贴 ---------- */
.calendar-card {
  position: relative;
  margin-bottom: var(--space-5);
  padding: var(--space-5) var(--space-2) var(--space-4);
  background: var(--color-bg-elevated);
  border: 1px dashed var(--color-primary-light);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-soft);
  transform: rotate(-0.6deg);
}
/* 顶部一条和纸胶带 */
.calendar-card::before {
  content: '';
  position: absolute;
  top: -11px;
  left: 50%;
  width: 88px;
  height: 22px;
  transform: translateX(-50%) rotate(-2deg);
  background: var(--color-primary-light);
  border-radius: 2px;
  opacity: 0.9;
}
.calendar-top {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  padding: 0 var(--space-3) var(--space-3);
}
.calendar-month {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text);
}
.calendar-hint {
  font-size: 11px;
  letter-spacing: 1px;
  color: var(--color-text-secondary);
}

.week-row {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 2px;
}
.day-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 72px;
  padding: var(--space-2) 0 var(--space-1);
  border-radius: var(--radius-sm);
}
.day-cell.is-today {
  background: var(--color-bg-soft);
  outline: 1.5px dashed var(--color-primary);
  outline-offset: -1.5px;
}
.week-label {
  font-size: 10px;
  color: var(--color-text-secondary);
}
.day-num {
  margin-top: 2px;
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text);
}
.day-sticker {
  margin-top: var(--space-1);
  font-size: 20px;
  line-height: 1;
}
.day-sticker--empty {
  color: var(--color-primary-light);
}

/* ---------- 贴纸页 ---------- */
.sticker-sheet {
  margin-bottom: var(--space-4);
  padding: var(--space-4);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}
.sheet-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: var(--space-3);
}
.sheet-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text);
}
.sheet-note {
  font-size: 11px;
  color: var(--color-text-secondary);
}

.sticker-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-2);
}
.sticker {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: var(--space-2) 0 var(--space-1);
  background: var(--color-bg);
  border: 2px solid transparent;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-family: inherit;
  transform: rotate(var(--tilt));
  transition: transform 0.2s, border-color 0.2s, box-shadow 0.2s;
}
.sticker:hover:not(:disabled) {
  transform: rotate(0deg) translateY(-2px);
}
.sticker--active {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-soft);
  transform: rotate(0deg) scale(1.06);
}
.sticker--active::after {
  content: '✓';
  position: absolute;
  top: -7px;
  right: -7px;
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  color: var(--color-text-inverse);
  background: var(--color-primary);
  border-radius: 50%;
}
.sticker:disabled {
  cursor: not-allowed;
  opacity: 0.65;
}
.sticker-emoji {
  font-size: 26px;
  line-height: 1.2;
}
.sticker-name {
  font-size: 11px;
  color: var(--color-text-secondary);
}

/* ---------- 便签 ---------- */
.note-card {
  margin-bottom: var(--space-4);
  padding: var(--space-4);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}
.note-label {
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
  background: var(--color-bg);
  color: var(--color-text);
  font-family: inherit;
  font-size: 15px;
  line-height: 1.6;
  resize: vertical;
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s;
}
.textarea:focus {
  border-color: var(--color-primary);
}
.textarea:disabled {
  opacity: 0.65;
}
.counter {
  margin-top: var(--space-2);
  text-align: right;
  font-size: 11px;
  color: var(--color-text-secondary);
}

.btn-submit {
  width: 100%;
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
.btn-submit:hover:not(:disabled) {
  background: var(--color-primary-dark);
}
.btn-submit:disabled {
  background: var(--color-primary-light);
  box-shadow: none;
  cursor: not-allowed;
}

.done-tip {
  margin-top: var(--space-3);
  text-align: center;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.toast {
  position: fixed;
  left: 50%;
  bottom: calc(56px + var(--space-5));
  transform: translateX(-50%);
  max-width: 80vw;
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-pill);
  background: rgba(74, 63, 58, 0.92);
  color: var(--color-text-inverse);
  font-size: 13px;
  white-space: nowrap;
  z-index: 20;
}
.toast-enter-active,
.toast-leave-active {
  transition: opacity 0.2s, transform 0.2s;
}
.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translate(-50%, 6px);
}
</style>
