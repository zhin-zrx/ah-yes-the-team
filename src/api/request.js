import axios from 'axios'

const service = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// 所有请求自动带上登录 token：后端从 Authorization: Bearer <token> 解析当前用户
service.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

service.interceptors.response.use(
  res => res.data,
  err => {
    // token 缺失/失效：清掉本地登录态并回登录页，避免停留在只报错的页面
    if (err.response?.status === 401) {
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
