import request from '@/utils/request'

// 登录：成功返回 { code, message, data: { token, tokenType, expiresIn, user } }
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 注册：成功返回 { code, message, data: UserVO }
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 当前登录用户：刷新页面后用本地 token 校验会话、同步最新用户资料
export function getCurrentUser() {
  return request({
    url: '/auth/me',
    method: 'get'
  })
}
