import { getEmotion } from './emotions'

/**
 * 打卡记录的本地缓存。
 *
 * 后端（master）目前只有提交接口 POST /api/checkin/submit，历史查询接口还在
 * wx 分支（GET /api/checkin/list），合入前先把成功的打卡落到 localStorage。
 * 接口合入后，把 loadCheckins 换成接口请求即可，页面不用改。
 */
const STORAGE_PREFIX = 'emotion-checkins:'

// 用本地时间拼 YYYY-MM-DD，避免 toISOString 在凌晨算到前一天
export function toDateKey(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function loadCheckins(userId) {
  try {
    const list = JSON.parse(localStorage.getItem(STORAGE_PREFIX + userId) || '[]')
    return Array.isArray(list) ? list : []
  } catch {
    return []
  }
}

// 同一天只保留一条（后端也做了防重），返回写入后的完整列表
export function saveCheckin(userId, record) {
  const next = loadCheckins(userId).filter(item => item.date !== record.date)
  next.push(record)
  localStorage.setItem(STORAGE_PREFIX + userId, JSON.stringify(next))
  return next
}

export function hasCheckedInToday(userId) {
  return loadCheckins(userId).some(item => item.date === toDateKey())
}

/**
 * 本周 7 天（周一开头），带日期 key / 星期几 / 是否今天。
 * 日历拼贴和周报都用它，保证两边日期口径一致。
 */
export function getWeekDays(base = new Date()) {
  const weekLabels = ['一', '二', '三', '四', '五', '六', '日']
  const dayOfWeek = base.getDay() || 7 // 周日 getDay() 是 0，按第 7 天算
  const monday = new Date(base)
  monday.setHours(0, 0, 0, 0)
  monday.setDate(base.getDate() - dayOfWeek + 1)

  return Array.from({ length: 7 }, (_, index) => {
    const date = new Date(monday)
    date.setDate(monday.getDate() + index)
    const key = toDateKey(date)
    return {
      key,
      dayNum: date.getDate(),
      weekLabel: weekLabels[index],
      isToday: key === toDateKey(base)
    }
  })
}

// 周报标题用的区间文案，如 11/17 - 11/23
export function getWeekRangeLabel(base = new Date()) {
  const days = getWeekDays(base)
  const format = key => key.slice(5).replace('-', '/')
  return `${format(days[0].key)} - ${format(days[6].key)}`
}

// 把打卡记录聚合成 ECharts 饼图数据，按次数从多到少排序
export function summarizeByEmotion(checkins) {
  const counts = new Map()

  for (const item of checkins) {
    const emotion = getEmotion(item.emotion)
    const current = counts.get(emotion.id) || {
      id: emotion.id,
      name: emotion.label,
      emoji: emotion.emoji,
      color: emotion.color,
      value: 0
    }
    current.value += 1
    counts.set(emotion.id, current)
  }

  return [...counts.values()].sort((a, b) => b.value - a.value)
}
