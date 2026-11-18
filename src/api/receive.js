import request from './request'

// 捞取音瓶：随机拿到一个「别人投递、且还没被捞过」的音瓶
// 后端接口：GET /api/member3/bottle/draw?userId=xxx（白名单，无需 token）
export function drawBottle(userId) {
  return request({
    url: '/member3/bottle/draw',
    method: 'get',
    params: { userId }
  })
}

// 回投（预制回复）：后端暂无独立的回复接口，这里复用投递接口，
// 把预制回复当作一个新的音瓶投回海里。数据里用 replyTo 记录原音瓶 id。
export function replyBottle(data) {
  return request({
    url: '/member3/bottle/drop',
    method: 'post',
    data
  })
}
