import { createRouter, createWebHistory } from 'vue-router'
// 引入 Pinia store，用于判断是否登录
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/', redirect: '/home' },
  { 
    path: '/login', 
    name: 'Login', 
    component: () => import('../views/Login.vue'),
    meta: { hideTabBar: true } // 隐藏底部导航
  },
  { 
    path: '/register', 
    name: 'Register', 
    component: () => import('../views/Register.vue'),
    meta: { hideTabBar: true } // 隐藏底部导航
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { requiresAuth: true } // 标记需要登录才能访问
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局路由守卫
router.beforeEach((to, from, next) => {
  // 必须在守卫内部调用 useUserStore()，否则会报错
  const userStore = useUserStore()
  const hasToken = userStore.token

  if (hasToken) {
    // 1. 已经登录了，如果还要去登录/注册页，直接强制踢回首页
    if (to.path === '/login' || to.path === '/register') {
      next('/home')
    } else {
      // 正常放行
      next()
    }
  } else {
    // 2. 没有 Token（未登录）
    if (to.meta.requiresAuth) {
      // 如果要去的页面需要登录，拦截到登录页
      alert('您还未登录，请先登录！')
      next('/login')
    } else {
      // 如果去的是公开页面（比如你们后续可能有的公开打卡墙），直接放行
      next()
    }
  }
})

export default router