import axios from 'axios'

// 登录、注册是公开接口：不需要携带旧 token，失败返回的 401 也只是业务提示，
// 不代表登录态失效。注意 /auth/me 不在这个名单里，它需要 token。
const PUBLIC_AUTH_PATHS = ['/auth/login', '/auth/register']

function isPublicAuthRequest(config) {
  const url = config?.url || ''
  return PUBLIC_AUTH_PATHS.some(path => url.startsWith(path))
}

const service = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// 所有业务请求自动带上登录 token：
// 打卡 /api/checkin/**、音瓶 /api/bottles/** 都靠它识别当前用户
service.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token && !isPublicAuthRequest(config)) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

service.interceptors.response.use(
  res => res.data,
  err => {
    // 只有非公开接口的 401 才代表 token 缺失/失效：清掉本地登录态并回登录页
    if (err.response?.status === 401 && !isPublicAuthRequest(err.config)) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    return Promise.reject(err)
  }
)

export default service
