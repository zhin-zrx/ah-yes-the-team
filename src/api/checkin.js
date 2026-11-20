import request from './request'

// 提交今日打卡，字段与后端 CheckInRequest 对齐：
// emotion 情绪标签 id（必填），content 打卡文字（必填）。
// 用户身份由后端从 Authorization token 解析，前端不传 userId。
// 后端接口：POST /api/checkin/submit
export function submitCheckin({ emotion, content }) {
  return request({
    url: '/checkin/submit',
    method: 'post',
    data: { emotion, content }
  })
}

// 拉取当前用户的全部打卡记录（按日期倒序）
// 后端接口：GET /api/checkin/list
// 返回 data: [{ id, emotion, content, checkDate }]
export function getCheckinList() {
  return request({
    url: '/checkin/list',
    method: 'get'
  })
}
