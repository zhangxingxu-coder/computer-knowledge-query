/**
 * 计算机知识查询软件 — 会话状态 Store 测试
 * 覆盖登录（setSession）、登出（logout）、恢复（restore）、登录态选择器
 * mock @/api/authApi 避免动态导入触发真实网络请求
 */

import { renderHook } from '@testing-library/react'
import { useSessionStore, useIsLoggedIn } from './sessionStore'

jest.mock('@/api/authApi', () => ({
  logout: jest.fn().mockResolvedValue({ success: true }),
}))

const NULL_SESSION = { token: null, 用户标识: null, 角色: null, 账号: null, 状态: null }

describe('sessionStore', () => {
  beforeEach(() => {
    localStorage.clear()
    useSessionStore.setState({ session: { ...NULL_SESSION } })
  })

  test('初始状态全部为 null', () => {
    const state = useSessionStore.getState()
    expect(state.session.token).toBeNull()
    expect(state.session.角色).toBeNull()
    expect(state.session.状态).toBeNull()
  })

  test('setSession 设置会话并持久化到 localStorage', () => {
    useSessionStore.getState().setSession({
      token: 'token-abc',
      用户标识: 'U-001',
      角色: '学习者',
      账号: 'user1',
    })
    expect(useSessionStore.getState().session.token).toBe('token-abc')
    expect(useSessionStore.getState().session.角色).toBe('学习者')
    expect(useSessionStore.getState().session.状态).toBe('启用')
    const raw = localStorage.getItem('ckq_session')
    expect(raw).not.toBeNull()
    expect(raw).toContain('token-abc')
  })

  test('logout 清除会话与 localStorage', () => {
    useSessionStore.getState().setSession({
      token: 'token-abc',
      用户标识: 'U-001',
      角色: '学习者',
      账号: 'user1',
    })
    useSessionStore.getState().logout()
    expect(useSessionStore.getState().session.token).toBeNull()
    expect(localStorage.getItem('ckq_session')).toBeNull()
  })

  test('restore 从 localStorage 恢复会话', () => {
    localStorage.setItem(
      'ckq_session',
      JSON.stringify({ token: 'xyz', 用户标识: 'U-002', 角色: '教师', 账号: 'u2', 状态: '启用' }),
    )
    useSessionStore.getState().restore()
    expect(useSessionStore.getState().session.token).toBe('xyz')
    expect(useSessionStore.getState().session.角色).toBe('教师')
  })

  test('useIsLoggedIn 在无 token 时为 false', () => {
    const { result } = renderHook(() => useIsLoggedIn())
    expect(result.current).toBe(false)
  })

  test('useIsLoggedIn 在有 token 时为 true', () => {
    useSessionStore.setState({
      session: { token: 'abc', 用户标识: 'U-001', 角色: '学习者', 账号: 'u1', 状态: '启用' },
    })
    const { result } = renderHook(() => useIsLoggedIn())
    expect(result.current).toBe(true)
  })
})