import { beforeEach, describe, expect, it, vi } from 'vitest'

// 用 mock 替换统一请求层，只验证“前端发给后端的路径/方法/字段”
vi.mock('../src/api/request', () => ({
  default: vi.fn()
}))

import request from '../src/api/request'
import { getCheckinList, submitCheckin } from '../src/api/checkin'
import { getCurrentUser, login, register } from '../src/api/auth'
import { dropBottle, listMyReplies } from '../src/api/bottle'
import { drawBottle, replyBottle } from '../src/api/receive'
import { changePassword, updateProfile } from '../src/api/user'

describe('前后端接口契约', () => {
  beforeEach(() => {
    request.mockReset()
    request.mockResolvedValue({ code: 200, message: '操作成功', data: null })
  })

  it('提交打卡：POST /checkin/submit，字段 emotion + content', async () => {
    await submitCheckin({ emotion: 'happy', content: '今天很开心' })

    expect(request).toHaveBeenCalledWith({
      url: '/checkin/submit',
      method: 'post',
      data: { emotion: 'happy', content: '今天很开心' }
    })
  })

  it('打卡列表：GET /checkin/list，不传 userId', async () => {
    await getCheckinList()

    expect(request).toHaveBeenCalledWith({
      url: '/checkin/list',
      method: 'get'
    })
  })

  it('登录：POST /auth/login', async () => {
    await login({ username: 'alice', password: 'secret123' })

    expect(request).toHaveBeenCalledWith({
      url: '/auth/login',
      method: 'post',
      data: { username: 'alice', password: 'secret123' }
    })
  })

  it('注册：POST /auth/register', async () => {
    await register({ username: 'alice', password: 'secret123' })

    expect(request).toHaveBeenCalledWith({
      url: '/auth/register',
      method: 'post',
      data: { username: 'alice', password: 'secret123' }
    })
  })

  it('当前用户：GET /auth/me', async () => {
    await getCurrentUser()

    expect(request).toHaveBeenCalledWith({
      url: '/auth/me',
      method: 'get'
    })
  })

  it('投递音瓶：POST /bottles/drop', async () => {
    await dropBottle({ emotion: 'calm', content: '漂向远方' })

    expect(request).toHaveBeenCalledWith({
      url: '/bottles/drop',
      method: 'post',
      data: { emotion: 'calm', content: '漂向远方' }
    })
  })

  it('捞取音瓶：GET /bottles/draw，不传 userId', async () => {
    await drawBottle()

    expect(request).toHaveBeenCalledWith({
      url: '/bottles/draw',
      method: 'get'
    })
  })

  it('回复音瓶：POST /bottles/reply，字段 bottleId + content', async () => {
    await replyBottle({ bottleId: 7, content: '抱抱你' })

    expect(request).toHaveBeenCalledWith({
      url: '/bottles/reply',
      method: 'post',
      data: { bottleId: 7, content: '抱抱你' }
    })
  })

  it('我的回复：GET /bottles/replies', async () => {
    await listMyReplies()

    expect(request).toHaveBeenCalledWith({
      url: '/bottles/replies',
      method: 'get'
    })
  })

  it('更新资料：PUT /users/me', async () => {
    await updateProfile({ nickname: '新昵称' })

    expect(request).toHaveBeenCalledWith({
      url: '/users/me',
      method: 'put',
      data: { nickname: '新昵称' }
    })
  })

  it('修改密码：PUT /users/me/password', async () => {
    await changePassword({ oldPassword: 'old12345', newPassword: 'new12345' })

    expect(request).toHaveBeenCalledWith({
      url: '/users/me/password',
      method: 'put',
      data: { oldPassword: 'old12345', newPassword: 'new12345' }
    })
  })
})
