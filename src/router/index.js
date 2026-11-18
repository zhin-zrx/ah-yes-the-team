import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue'),
{
  path: '/checkin',
  name: 'Checkin',
  component: () => import('../views/Checkin.vue'),
  meta: { requiresAuth: true } // 需要登录才能访问
},
{
  path: '/bottle',
  name: 'Bottle',
  component: () => import('../views/Bottle.vue'),
  meta: { requiresAuth: true } // 音瓶投递页，同样需要登录
},
{
  path: '/receive',
  name: 'Receive',
  component: () => import('../views/Receive.vue'),
  meta: { requiresAuth: true } // 音瓶接收页，同样需要登录
},

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：防止没登录的人乱跑
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    alert('您还未登录，请先登录！')
    next('/login')
  } else {
    next()
  }
})

export default router