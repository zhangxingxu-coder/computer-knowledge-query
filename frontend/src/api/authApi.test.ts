/**
 * 计算机知识查询软件 — 认证 API 测试
 * 覆盖登录（凭证+token 持久化）、登出（token 清除）、会话查询
 */

jest.mock('./client', () => ({
  get: jest.fn(),
  post: jest.fn(),
  setToken: jest.fn(),
  clearToken: jest.fn(),
}))

import { get, post, setToken, clearToken } from './client'
import { login, logout, fetchSession } from './authApi'

describe('authApi', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  test('login 提交账号密码并持久化 token', async () => {
    const resp = { token: 'token-abc', 用户标识: 'U-001', 角色: '学习者' }
    post.mockResolvedValue(resp)
    await expect(login('user1', 'password123')).resolves.toEqual(resp)
    expect(post).toHaveBeenCalledWith('/auth/login', { 账号: 'user1', 密码: 'password123' })
    expect(setToken).toHaveBeenCalledWith('token-abc')
  })

  test('logout 调用退出接口并清除 token', async () => {
    post.mockResolvedValue({ success: true })
    await logout()
    expect(post).toHaveBeenCalledWith('/auth/logout', {})
    expect(clearToken).toHaveBeenCalled()
  })

  test('fetchSession 调用 GET /auth/session', async () => {
    const resp = { 用户标识: 'U-001', 角色: '学习者', 状态: '启用' }
    get.mockResolvedValue(resp)
    await expect(fetchSession()).resolves.toEqual(resp)
    expect(get).toHaveBeenCalledWith('/auth/session')
  })
})