import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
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
  },
  // 下面是队友新增的页面，保留！
  {
    path: '/checkin',
    name: 'Checkin',
    component: () => import('../views/Checkin.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/report',
    name: 'Report',
    component: () => import('../views/Report.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/bottle',
    name: 'Bottle',
    component: () => import('../views/Bottle.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/receive',
    name: 'Receive',
    component: () => import('../views/Receive.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const hasToken = userStore.token

  if (hasToken) {
    if (to.path === '/login' || to.path === '/register') {
      next('/home')
    } else {
      next()
    }
  } else {
    if (to.meta.requiresAuth) {
      alert('您还未登录，请先登录！')
      next('/login')
    } else {
      next()
    }
  }
})

export default router