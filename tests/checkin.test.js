import { describe, it, expect } from 'vitest'
import {
  mergeCheckins,
  normalizeCheckin,
  summarizeByEmotion
} from '../src/utils/checkin'

describe('打卡数据与成员3后端字段对齐', () => {
  it('把 CheckInVO 的 checkDate 转成页面统一使用的 date', () => {
    const record = {
      id: 1,
      emotion: 'happy',
      content: '今天很开心',
      checkDate: '2026-11-20'
    }

    expect(normalizeCheckin(record)).toEqual({
      id: 1,
      date: '2026-11-20',
      emotion: 'happy',
      content: '今天很开心',
      createdAt: ''
    })
  })

  it('LocalDate 带时间部分时只保留日期', () => {
    expect(
      normalizeCheckin({ emotion: 'calm', content: '散步', checkDate: '2026-11-20T00:00:00' }).date
    ).toBe('2026-11-20')
  })

  it('兼容本地旧缓存里的 emotionTag 字段', () => {
    expect(
      normalizeCheckin({ date: '2026-11-19', emotionTag: 'sad', content: '有点累' }).emotion
    ).toBe('sad')
  })

  it('没有日期的记录直接丢弃', () => {
    expect(normalizeCheckin({ emotion: 'happy', content: '缺日期' })).toBeNull()
  })

  it('同一天以服务端记录为准，仅本地存在的记录保留', () => {
    const local = [
      { date: '2026-11-19', emotion: 'sad', content: '本地旧记录' },
      { date: '2026-11-20', emotion: 'calm', content: '本地今天' }
    ]
    const remote = [
      { date: '2026-11-20', emotion: 'happy', content: '服务端今天' }
    ]

    expect(mergeCheckins(local, remote)).toEqual([
      { date: '2026-11-19', emotion: 'sad', content: '本地旧记录' },
      { date: '2026-11-20', emotion: 'happy', content: '服务端今天' }
    ])
  })

  it('周报按情绪聚合，次数从多到少', () => {
    const summary = summarizeByEmotion([
      { emotion: 'happy' },
      { emotion: 'happy' },
      { emotion: 'calm' }
    ])

    expect(summary.map(item => item.id)).toEqual(['happy', 'calm'])
    expect(summary[0].value).toBe(2)
  })
})
