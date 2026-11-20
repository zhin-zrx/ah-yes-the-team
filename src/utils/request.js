import axios from 'axios'
import router from '@/router' // 引入你的路由实例，用于跳转

// 创建 axios 实例
const request = axios.create({
  // 优先从环境变量读取，如果没有则默认 /api
  baseURL: import.meta.env.VITE_APP_BASE_API || '/api',
  timeout: 5000 // 请求超时时间
})

// ==========================================
// 1. 请求拦截器：统一带上 Token
// ==========================================
request.interceptors.request.use(
  config => {
    // 从 localStorage 获取 token（如果你用了 pinia 持久化，也可以改成从 store 里拿）
    const token = localStorage.getItem('token')
    if (token) {
      // 根据你们后端的实际要求拼接，常见的是 Bearer token 或者直接 token
      config.headers['Authorization'] = `Bearer ${token}` 
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// ==========================================
// 2. 响应拦截器：统一处理业务状态码和网络异常
// ==========================================
request.interceptors.response.use(
  response => {
    const res = response.data

    // 【解决评审 P2 问题】后端返回 HTTP 200，但业务 code 失败的情况
    // 假设你们约定的成功 code 是 200 或 0，如果是其它说明业务失败
    if (res.code && res.code !== 200 && res.code !== 0) {
      // 业务报错统一提示
      alert(res.message || '操作失败')
      
      // 如果业务码也是 401，说明 token 失效
      if (res.code === 401) {
        localStorage.removeItem('token')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message || 'Error'))
    }

    // 业务成功，直接返回数据给前端组件
    return res
  },
  error => {
    // 【解决评审 P2 问题】这里处理真正的 HTTP 网络错误（如 400, 401, 500 等）
    let message = ''
    
    if (error.response) {
      const status = error.response.status
      // 尝试读取后端返回的自定义错误信息（对应评审要求的 error.response.data.message）
      const backendMsg = error.response.data?.message || error.response.data?.error

      switch (status) {
        case 401:
          message = '登录已过期，请重新登录'
          localStorage.removeItem('token')
          router.push('/login')
          break
        case 403:
          message = '没有权限访问该资源'
          break
        case 404:
          message = '请求的接口不存在 (404)'
          break
        case 500:
          message = '服务器内部错误 (500)'
          break
        default:
          // 如果后端有具体的报错文案，就显示后端的，否则显示状态码
          message = backendMsg || `请求失败 (${status})`
      }
    } else if (error.request) {
      // 请求发出去了，但没有收到响应（比如断网了）
      message = '网络连接超时，请检查网络后重试'
    } else {
      // 请求配置出错
      message = error.message
    }

    // 统一弹出错误提示
    alert(message)
    return Promise.reject(error)
  }
)

// 4. 导出实例
export default request