import { getEmotion } from './emotions'
import { getCheckinList } from '../api/checkin'

/**
 * 打卡记录的缓存与聚合。
 *
 * 数据源优先用成员 3 的后端接口 GET /api/checkin/list；网络失败时退回
 * localStorage，保证断网也能看到历史。接口返回的 checkDate 在写入缓存前
 * 统一成页面使用的 date 字段，页面只认 date / emotion / content。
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
 * 把后端 CheckInVO（{ id, emotion, content, checkDate }）转成页面统一格式。
 * 同时兼容本地旧缓存里的 { date, emotion, content }，缺少日期的记录直接丢弃。
 */
export function normalizeCheckin(record) {
  if (!record) return null
  const date = record.checkDate || record.date
  if (!date) return null
  return {
    id: record.id,
    date: String(date).slice(0, 10), // LocalDate 可能带时间部分，只取 YYYY-MM-DD
    emotion: record.emotion || record.emotionTag || '',
    content: record.content || '',
    createdAt: record.createdAt || ''
  }
}

// 用服务端数据覆盖本地缓存（同一天以服务端为准，服务端没有的本地记录保留）
export function mergeCheckins(localRecords, remoteRecords) {
  const byDate = new Map()
  for (const item of localRecords || []) {
    if (item?.date) byDate.set(item.date, item)
  }
  for (const item of remoteRecords || []) {
    if (item?.date) byDate.set(item.date, item)
  }
  return [...byDate.values()]
}

export function replaceCheckins(userId, records) {
  const list = (records || []).map(normalizeCheckin).filter(Boolean)
  localStorage.setItem(STORAGE_PREFIX + userId, JSON.stringify(list))
  return list
}

/**
 * 拉取当前用户的打卡记录：后端成功就用后端（并把合并结果写回本地），
 * 失败时抛错，由页面决定是否继续用本地缓存。
 */
export async function loadRemoteCheckins(userId) {
  const res = await getCheckinList()
  if (res.code !== 200) {
    throw new Error(res.message || '获取打卡记录失败')
  }
  const remote = (res.data || []).map(normalizeCheckin).filter(Boolean)
  return replaceCheckins(userId, mergeCheckins(loadCheckins(userId), remote))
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
