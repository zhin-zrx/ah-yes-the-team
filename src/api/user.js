import request from '@/utils/request'

// 更新当前用户资料（昵称/头像；字段 null 表示不修改，头像传空字符串表示清空）
// 后端接口：PUT /api/users/me，返回 UserVO
export function updateProfile(data) {
  return request({
    url: '/users/me',
    method: 'put',
    data
  })
}

// 修改密码（校验原密码后写入新密码，新密码 8-32 位）
// 后端接口：PUT /api/users/me/password，body { oldPassword, newPassword }
export function changePassword(data) {
  return request({
    url: '/users/me/password',
    method: 'put',
    data
  })
}
