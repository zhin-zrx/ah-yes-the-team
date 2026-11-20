import request from '@/utils/request'

// 投递音瓶：把此刻的心情文字 + 情绪标签装进瓶子里
// 后端接口：POST /api/bottles/drop（JWT 鉴权，userId 由 token 解析）
export function dropBottle(data) {
  return request({
    url: '/bottles/drop',
    method: 'post',
    data
  })
}
