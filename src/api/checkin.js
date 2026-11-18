import request from './request'

// 提交今日打卡：userId + 情绪标签 + 可选文字
// 后端接口：POST /api/member3/checkin（成员3，白名单无需 token）
export function submitCheckin(data) {
  return request({
    url: '/member3/checkin',
    method: 'post',
    data
  })
}
