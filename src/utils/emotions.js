/**
 * 情绪标签统一定义（成员5：打卡 / 周报 / 历史共用）。
 * id 与音瓶模块保持一致，后端按字符串原样存储。
 * color 给 ECharts 用：图表读不到 CSS 变量，所以色值集中在这里维护。
 */
export const EMOTIONS = [
  { id: 'happy', label: '开心', emoji: '😊', color: '#FFB35C' },
  { id: 'calm', label: '平静', emoji: '😌', color: '#8FC8B5' },
  { id: 'excited', label: '期待', emoji: '🤩', color: '#FF8FA3' },
  { id: 'sad', label: '难过', emoji: '😔', color: '#8FA8D6' },
  { id: 'anxious', label: '焦虑', emoji: '😰', color: '#C3A6E0' },
  { id: 'angry', label: '生气', emoji: '😠', color: '#E98074' },
  { id: 'lonely', label: '孤独', emoji: '🥺', color: '#A9B7C6' },
  { id: 'grateful', label: '感恩', emoji: '🙏', color: '#E6B566' }
]

const FALLBACK = { label: '心情', emoji: '💭', color: '#FFC75F' }

// 未知 id（例如以后后端新增情绪）兜底成「心情」，避免页面空白
export function getEmotion(id) {
  return EMOTIONS.find(item => item.id === id) || { ...FALLBACK, id }
}
