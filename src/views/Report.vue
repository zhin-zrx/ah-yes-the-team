<template>
  <div class="report-page">
    <header class="page-header">
      <p class="eyebrow">EMOTION WEEKLY</p>
      <h1 class="page-title">情绪周报</h1>
      <p class="page-subtitle">{{ weekRangeLabel }} · 本周心情拼图</p>
    </header>

    <p v-if="isDemo" class="demo-tip">
      这周还没有打卡，先展示示例数据；打卡后会自动换成你的真实记录
    </p>

    <section class="chart-card">
      <div ref="chartRef" class="chart-box"></div>
    </section>

    <section class="summary">
      <div class="summary-item">
        <strong>{{ totalCount }}</strong>
        <span>次打卡</span>
      </div>
      <div class="summary-item">
        <strong>{{ checkinDays }}</strong>
        <span>天记录</span>
      </div>
      <div class="summary-item">
        <strong>{{ mainMood.emoji }}</strong>
        <span>主导 · {{ mainMood.name }}</span>
      </div>
    </section>

    <button type="button" class="share-btn" @click="showPoster = true">
      生成分享海报
    </button>

    <section class="recent">
      <div class="recent-head">
        <h2 class="recent-title">最近打卡</h2>
        <router-link to="/review" class="recent-link">全部记录 →</router-link>
      </div>
      <p v-if="!recentCheckins.length" class="recent-empty">
        还没有打卡记录，去贴一张心情贴纸吧～
      </p>
      <ul v-else class="recent-list">
        <li v-for="item in recentCheckins" :key="item.date" class="recent-item">
          <span class="recent-emoji">{{ item.emoji }}</span>
          <div class="recent-main">
            <span class="recent-mood">{{ item.label }} · {{ item.date }}</span>
            <span class="recent-content">{{ item.content || '只贴了一张贴纸' }}</span>
          </div>
        </li>
      </ul>
    </section>

    <!-- 分享海报：CSS 绘制的氛围感卡片，可直接截图 -->
    <transition name="fade">
      <div v-if="showPoster" class="poster-mask" @click="showPoster = false">
        <div class="poster-wrap" @click.stop>
          <div class="poster">
            <span class="tape tape--left"></span>
            <span class="tape tape--right"></span>

            <p class="poster-eyebrow">EMOTION WEEKLY</p>
            <h3 class="poster-title">我的情绪周报</h3>
            <p class="poster-range">{{ weekRangeLabel }}</p>

            <div class="poster-mood">
              <span class="poster-emoji">{{ mainMood.emoji }}</span>
              <p class="poster-mood-label">主导情绪 · {{ mainMood.name }}</p>
            </div>

            <div class="poster-stats">
              <div class="poster-stat">
                <strong>{{ totalCount }}</strong>
                <span>次打卡</span>
              </div>
              <div class="poster-stat">
                <strong>{{ checkinDays }}</strong>
                <span>天记录</span>
              </div>
            </div>

            <div class="poster-bars">
              <div v-for="item in chartData" :key="item.name" class="bar-row">
                <span class="bar-name">{{ item.emoji }} {{ item.name }}</span>
                <div class="bar-track">
                  <i :style="{ width: barWidth(item.value), background: item.color }"></i>
                </div>
                <span class="bar-value">{{ item.value }}</span>
              </div>
            </div>

            <p class="poster-quote">安放你的每一种情绪 ✨</p>
            <p class="poster-foot">啊对对队 · 情绪陪伴</p>
          </div>

          <div class="poster-actions">
            <button type="button" class="btn-ghost" @click="showPoster = false">关闭</button>
            <button type="button" class="btn-save" @click="downloadPoster">保存海报</button>
          </div>
          <p class="poster-hint">也可以直接截图保存这张卡片</p>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
// 按需引入 ECharts，避免把整包（1MB+）打进周报页面
import * as echarts from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { LegendComponent, TitleComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([PieChart, LegendComponent, TitleComponent, TooltipComponent, CanvasRenderer])
import { getEmotion } from '../utils/emotions'
import { currentUserId } from '../utils/user'
import {
  getWeekDays,
  getWeekRangeLabel,
  loadCheckins,
  loadRemoteCheckins,
  summarizeByEmotion
} from '../utils/checkin'

// 登录用户 id 优先，登录接口未返回 user 时从 token 的 sub 兜底
const userId = computed(() => currentUserId())

// 数据源：成员 3 的后端 GET /api/checkin/list，失败时退回本地缓存
const allCheckins = ref(loadCheckins(userId.value))
const weekKeys = getWeekDays().map(day => day.key)
const weekRangeLabel = getWeekRangeLabel()

const weekCheckins = computed(() =>
  allCheckins.value.filter(item => weekKeys.includes(item.date))
)

// 本周没有记录时用示例数据撑起图表，页面上有明确提示
const DEMO_CHART = [
  { name: '开心', emoji: '😊', color: '#FFB35C', value: 4 },
  { name: '平静', emoji: '😌', color: '#8FC8B5', value: 2 },
  { name: '焦虑', emoji: '😰', color: '#C3A6E0', value: 2 },
  { name: '期待', emoji: '🤩', color: '#FF8FA3', value: 1 },
  { name: '难过', emoji: '😔', color: '#8FA8D6', value: 1 }
]

const isDemo = computed(() => weekCheckins.value.length === 0)
const chartData = computed(() =>
  isDemo.value ? DEMO_CHART : summarizeByEmotion(weekCheckins.value)
)
const totalCount = computed(() =>
  chartData.value.reduce((sum, item) => sum + item.value, 0)
)
const checkinDays = computed(() =>
  isDemo.value ? 5 : new Set(weekCheckins.value.map(item => item.date)).size
)
const mainMood = computed(() => chartData.value[0])

const recentCheckins = computed(() =>
  [...allCheckins.value]
    .sort((a, b) => b.date.localeCompare(a.date))
    .slice(0, 3)
    .map(item => {
      const emotion = getEmotion(item.emotion)
      return { ...item, label: emotion.label, emoji: emotion.emoji }
    })
)

function barWidth(value) {
  return `${Math.max((value / totalCount.value) * 100, 8)}%`
}

/* ---------------- ECharts ---------------- */
const chartRef = ref(null)
let chart = null

function renderChart() {
  if (!chart) return
  chart.setOption(
    {
      color: chartData.value.map(item => item.color),
      title: {
        text: String(totalCount.value),
        subtext: '次打卡',
        left: 'center',
        top: '31%',
        itemGap: 2,
        textStyle: { fontSize: 26, fontWeight: 700, color: '#4A3F3A' },
        subtextStyle: { fontSize: 12, color: '#8C7B73' }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}：{c} 次（{d}%）'
      },
      legend: {
        bottom: 0,
        icon: 'circle',
        itemWidth: 8,
        itemHeight: 8,
        itemGap: 14,
        textStyle: { color: '#8C7B73', fontSize: 12 }
      },
      series: [
        {
          type: 'pie',
          radius: ['46%', '68%'],
          center: ['50%', '44%'],
          avoidLabelOverlap: true,
          itemStyle: {
            borderColor: '#FFF7F2',
            borderWidth: 3,
            borderRadius: 8
          },
          label: { show: false },
          labelLine: { show: false },
          emphasis: { scale: true, scaleSize: 6 },
          data: chartData.value.map(item => ({
            name: item.name,
            value: item.value,
            itemStyle: { color: item.color }
          }))
        }
      ]
    },
    true
  )
}

function handleResize() {
  chart?.resize()
}

onMounted(async () => {
  chart = echarts.init(chartRef.value)
  renderChart()
  window.addEventListener('resize', handleResize)

  // 拉到服务端记录后重绘一次，保证周报和打卡页看到的是同一份数据
  try {
    allCheckins.value = await loadRemoteCheckins(userId.value)
    renderChart()
  } catch (error) {
    console.warn('拉取打卡记录失败，先用本地缓存：', error)
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
  chart = null
})

/* ---------------- 海报 ---------------- */
const showPoster = ref(false)

// 用 Canvas 再画一张同款海报，点「保存海报」直接下载 PNG，不依赖额外库
function downloadPoster() {
  const width = 750
  const height = 1100
  const canvas = document.createElement('canvas')
  canvas.width = width
  canvas.height = height
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  const background = ctx.createLinearGradient(0, 0, width, height)
  background.addColorStop(0, '#FFF7F2')
  background.addColorStop(0.6, '#FFEDE3')
  background.addColorStop(1, '#FFD8C2')
  ctx.fillStyle = background
  ctx.fillRect(0, 0, width, height)

  // 背景装饰圆点
  ctx.fillStyle = 'rgba(255, 154, 118, 0.16)'
  ;[[90, 140, 46], [660, 260, 30], [120, 960, 26], [640, 880, 54]].forEach(
    ([x, y, r]) => {
      ctx.beginPath()
      ctx.arc(x, y, r, 0, Math.PI * 2)
      ctx.fill()
    }
  )

  // 白色卡片
  ctx.fillStyle = '#FFFFFF'
  roundRect(ctx, 60, 70, 630, 960, 40)
  ctx.fill()

  // 顶部胶带
  ctx.save()
  ctx.translate(width / 2, 88)
  ctx.rotate(-0.06)
  ctx.fillStyle = 'rgba(255, 216, 194, 0.9)'
  ctx.fillRect(-80, -18, 160, 36)
  ctx.restore()

  ctx.textAlign = 'center'
  ctx.fillStyle = '#8C7B73'
  ctx.font = '22px "Microsoft YaHei", sans-serif'
  ctx.fillText('EMOTION WEEKLY', width / 2, 165)

  ctx.fillStyle = '#4A3F3A'
  ctx.font = 'bold 46px "Microsoft YaHei", sans-serif'
  ctx.fillText('我的情绪周报', width / 2, 235)

  ctx.fillStyle = '#8C7B73'
  ctx.font = '24px "Microsoft YaHei", sans-serif'
  ctx.fillText(`${weekRangeLabel} · 本周记录`, width / 2, 285)

  ctx.font = '110px "Segoe UI Emoji", "Microsoft YaHei", sans-serif'
  ctx.fillText(mainMood.value.emoji, width / 2, 425)

  ctx.fillStyle = '#4A3F3A'
  ctx.font = 'bold 34px "Microsoft YaHei", sans-serif'
  ctx.fillText(`主导情绪 · ${mainMood.value.name}`, width / 2, 485)

  ctx.fillStyle = '#8C7B73'
  ctx.font = '26px "Microsoft YaHei", sans-serif'
  ctx.fillText(
    `打卡 ${totalCount.value} 次 · 记录 ${checkinDays.value} 天`,
    width / 2,
    532
  )

  // 情绪分布条
  const startY = 590
  const rowHeight = 330 / Math.max(chartData.value.length, 1)
  chartData.value.forEach((item, index) => {
    const y = startY + index * rowHeight
    const ratio = totalCount.value ? item.value / totalCount.value : 0

    ctx.textAlign = 'left'
    ctx.fillStyle = '#4A3F3A'
    ctx.font = '22px "Microsoft YaHei", sans-serif'
    ctx.fillText(`${item.emoji} ${item.name}`, 130, y + rowHeight / 2 + 8)

    ctx.fillStyle = '#FFEDE3'
    roundRect(ctx, 300, y + rowHeight / 2 - 10, 300, 20, 10)
    ctx.fill()

    ctx.fillStyle = item.color
    roundRect(ctx, 300, y + rowHeight / 2 - 10, Math.max(300 * ratio, 16), 20, 10)
    ctx.fill()

    ctx.textAlign = 'right'
    ctx.fillStyle = '#8C7B73'
    ctx.fillText(String(item.value), 640, y + rowHeight / 2 + 8)
  })

  ctx.textAlign = 'center'
  ctx.fillStyle = '#F47B54'
  ctx.font = '30px "Microsoft YaHei", sans-serif'
  ctx.fillText('安放你的每一种情绪 ✨', width / 2, 955)

  ctx.fillStyle = '#8C7B73'
  ctx.font = '20px "Microsoft YaHei", sans-serif'
  ctx.fillText('啊对对队 · 情绪陪伴', width / 2, 998)

  const link = document.createElement('a')
  link.download = `情绪周报_${weekRangeLabel.replace(/[\s/]/g, '')}.png`
  link.href = canvas.toDataURL('image/png')
  link.click()
}

function roundRect(ctx, x, y, width, height, radius) {
  ctx.beginPath()
  ctx.moveTo(x + radius, y)
  ctx.arcTo(x + width, y, x + width, y + height, radius)
  ctx.arcTo(x + width, y + height, x, y + height, radius)
  ctx.arcTo(x, y + height, x, y, radius)
  ctx.arcTo(x, y, x + width, y, radius)
  ctx.closePath()
}
</script>

<style scoped>
/* 颜色/圆角/阴影统一走 src/styles/variables.css 的主题变量 */
.report-page {
  min-height: 100vh;
  max-width: 480px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-4) 96px; /* 底部留白避开 TabBar */
  box-sizing: border-box;
}

.page-header {
  margin-bottom: var(--space-4);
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

.demo-tip {
  margin-bottom: var(--space-3);
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-md);
  background: var(--color-bg-soft);
  color: var(--color-text-secondary);
  font-size: 12px;
  line-height: 1.5;
  text-align: center;
}

.chart-card {
  padding: var(--space-2);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}
.chart-box {
  width: 100%;
  height: 300px;
}

.summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-2);
  margin: var(--space-4) 0;
}
.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: var(--space-3) var(--space-1);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}
.summary-item strong {
  font-size: 20px;
  color: var(--color-primary-dark);
}
.summary-item span {
  font-size: 11px;
  color: var(--color-text-secondary);
}

.share-btn {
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
.share-btn:hover {
  background: var(--color-primary-dark);
}

/* ---------- 最近打卡 ---------- */
.recent {
  margin-top: var(--space-5);
}
.recent-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: var(--space-3);
}
.recent-title {
  margin: 0;
  font-size: 16px;
  color: var(--color-text);
}
.recent-link {
  font-size: 12px;
  color: var(--color-primary-dark);
  text-decoration: none;
}
.recent-empty {
  padding: var(--space-5) 0;
  text-align: center;
  font-size: 13px;
  color: var(--color-text-secondary);
}
.recent-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}
.recent-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3);
  background: var(--color-bg-elevated);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}
.recent-emoji {
  font-size: 24px;
  line-height: 1;
}
.recent-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}
.recent-mood {
  font-size: 14px;
  color: var(--color-text);
}
.recent-content {
  font-size: 12px;
  color: var(--color-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ---------- 海报 ---------- */
.poster-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-4);
  background: rgba(74, 63, 58, 0.45);
}
.poster-wrap {
  width: 100%;
  max-width: 340px;
  max-height: 92vh;
  overflow-y: auto;
}
.poster {
  position: relative;
  padding: var(--space-6) var(--space-5) var(--space-5);
  border-radius: var(--radius-lg);
  background:
    radial-gradient(circle at 14% 6%, rgba(255, 255, 255, 0.85), transparent 34%),
    linear-gradient(160deg, var(--color-bg) 0%, var(--color-bg-soft) 55%, var(--color-primary-light) 100%);
  box-shadow: var(--shadow-card);
  text-align: center;
  color: var(--color-text);
  overflow: hidden;
}
.poster::before,
.poster::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.35);
}
.poster::before {
  width: 120px;
  height: 120px;
  top: -40px;
  left: -40px;
}
.poster::after {
  width: 160px;
  height: 160px;
  bottom: -70px;
  right: -60px;
}
.tape {
  position: absolute;
  top: 12px;
  width: 64px;
  height: 16px;
  background: rgba(255, 255, 255, 0.65);
  border-radius: 2px;
}
.tape--left {
  left: -18px;
  transform: rotate(-32deg);
}
.tape--right {
  right: -18px;
  transform: rotate(32deg);
}

.poster-eyebrow {
  position: relative;
  margin: 0 0 var(--space-1);
  font-size: 10px;
  letter-spacing: 2px;
  color: var(--color-text-secondary);
}
.poster-title {
  position: relative;
  margin: 0 0 var(--space-1);
  font-size: 22px;
  color: var(--color-text);
}
.poster-range {
  position: relative;
  margin: 0 0 var(--space-4);
  font-size: 12px;
  color: var(--color-text-secondary);
}
.poster-mood {
  position: relative;
  margin-bottom: var(--space-4);
}
.poster-emoji {
  display: block;
  font-size: 56px;
  line-height: 1.2;
}
.poster-mood-label {
  margin: var(--space-1) 0 0;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text);
}
.poster-stats {
  position: relative;
  display: flex;
  justify-content: center;
  gap: var(--space-6);
  margin-bottom: var(--space-4);
}
.poster-stat {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.poster-stat strong {
  font-size: 20px;
  color: var(--color-primary-dark);
}
.poster-stat span {
  font-size: 10px;
  color: var(--color-text-secondary);
}
.poster-bars {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  margin-bottom: var(--space-4);
  text-align: left;
}
.bar-row {
  display: grid;
  grid-template-columns: 66px 1fr 20px;
  align-items: center;
  gap: var(--space-2);
}
.bar-name {
  font-size: 11px;
  color: var(--color-text);
}
.bar-track {
  height: 8px;
  border-radius: var(--radius-pill);
  background: rgba(255, 255, 255, 0.6);
  overflow: hidden;
}
.bar-track i {
  display: block;
  height: 100%;
  border-radius: var(--radius-pill);
}
.bar-value {
  font-size: 11px;
  text-align: right;
  color: var(--color-text-secondary);
}
.poster-quote {
  position: relative;
  margin: 0 0 var(--space-2);
  font-size: 14px;
  color: var(--color-primary-dark);
}
.poster-foot {
  position: relative;
  margin: 0;
  font-size: 10px;
  letter-spacing: 1px;
  color: var(--color-text-secondary);
}

.poster-actions {
  display: flex;
  gap: var(--space-2);
  margin-top: var(--space-3);
}
.btn-ghost,
.btn-save {
  flex: 1;
  padding: var(--space-3);
  border-radius: var(--radius-pill);
  font-family: inherit;
  font-size: 14px;
  cursor: pointer;
}
.btn-ghost {
  border: 1px solid var(--color-primary-light);
  background: var(--color-bg-elevated);
  color: var(--color-text-secondary);
}
.btn-save {
  border: none;
  background: var(--color-primary);
  color: var(--color-text-inverse);
}
.poster-hint {
  margin: var(--space-2) 0 0;
  text-align: center;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.85);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
