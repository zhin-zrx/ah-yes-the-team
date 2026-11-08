import axios from 'axios'

// 1. 创建 axios 实例
const request = axios.create({
  baseURL: '/api', // 这里的 /api 和你 vite.config.js 里的代理前缀要对应
  timeout: 10000
})

// 2. 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}` 
    }
    return config
  },
  error => Promise.reject(error)
)

// 3. 响应拦截器
request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response && error.response.status === 401) {
      alert('登录已过期，请重新登录！')
      localStorage.removeItem('token')
      window.location.href = '/login'
    } else {
      alert(error.response?.data?.message || '网络请求出错')
    }
    return Promise.reject(error)
  }
)

// 4. 导出实例（非常重要！）
export default request