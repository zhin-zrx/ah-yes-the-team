import axios from 'axios'

const service = axios.create({
  baseURL: '/api',
  timeout: 5000
})

service.interceptors.request.use(config => {
  return config
})

service.interceptors.response.use(
  res => res.data,
  err => Promise.reject(err)
)

export default service
