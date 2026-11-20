import request from '@/utils/request'

// 捞取音瓶：随机拿到一个「别人投递、且还没被捞过」的音瓶
// 后端接口：GET /api/bottles/draw（JWT 鉴权，userId 由 token 解析）
export function drawBottle() {
  return request({
    url: '/bottles/draw',
    method: 'get'
  })
}

// 回复捞到的音瓶：写回给原瓶作者
// 后端接口：POST /api/bottles/reply，body { bottleId, content }
export function replyBottle(data) {
  return request({
    url: '/bottles/reply',
    method: 'post',
    data
  })
}
