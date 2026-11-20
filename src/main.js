import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router' // 引入路由
import { createPinia } from 'pinia' // 引入状态管理
import { useUserStore } from './stores/user'

const app = createApp(App)
const pinia = createPinia()

app.use(router) // 挂载路由
app.use(pinia) // 挂载 Pinia

// 有本地 token 时先校验一次登录态，保证后续打卡/音瓶请求用的是有效用户
useUserStore(pinia).restoreSession()

app.mount('#app')
