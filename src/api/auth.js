import request from '../utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/auth/register', // 如果注册也是这个路径规律的话
    method: 'post',
    data
  })
}