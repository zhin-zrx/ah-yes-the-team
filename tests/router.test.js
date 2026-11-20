import { describe, it, expect } from 'vitest'
import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

// 冒烟测试：直接读路由源码做文本断言，不需要 DOM 或构建，CI 里跑得最快最稳。
const __dirname = dirname(fileURLToPath(import.meta.url))
const routerSource = readFileSync(
  resolve(__dirname, '../src/router/index.js'),
  'utf-8'
)

describe('路由配置冒烟测试', () => {
  it('包含所有主要页面的路由', () => {
    const requiredPaths = [
      '/home',
      '/checkin',
      '/report',
      '/bottle',
      '/receive',
      '/login',
      '/register',
      '/review',
      '/replies',
      '/profile'
    ]
    for (const path of requiredPaths) {
      expect(routerSource).toContain(`path: '${path}'`)
    }
  })

  it('根路径重定向到首页', () => {
    expect(routerSource).toContain("path: '/', redirect: '/home'")
  })

  it('登录和注册页隐藏 TabBar', () => {
    // 两个页面各自带 hideTabBar 标记
    const hideTabBarCount = (routerSource.match(/hideTabBar: true/g) || []).length
    expect(hideTabBarCount).toBe(2)
  })
})
