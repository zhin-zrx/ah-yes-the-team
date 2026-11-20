import request from './request'

// 提交今日打卡：情绪标签 + 文字
// 后端接口：POST /api/checkin/submit
export function submitCheckin(data) {
  return request({
    url: '/checkin/submit',
    method: 'post',
    data
  })
}
