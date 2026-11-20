import request from './request'

// 投递音瓶：把此刻的心情文字 + 情绪标签装进瓶子里
// 后端接口：POST /api/member3/bottle/drop（白名单，无需 token）
export function dropBottle(data) {
  return request({
    url: '/member3/bottle/drop',
    method: 'post',
    data
  })
}
