/**
 * 计算机知识查询软件 — 会话状态管理
 *
 * 严格遵循 design.md 第 3.1 节 与 tasks.md T-030：
 * - Zustand 4 管理会话状态（token、用户标识、角色）
 * - 登录后持久化，退出清除
 * - localStorage 持久化（跨会话保留）
 */

import { create } from 'zustand'
import type { SessionState, UserRole, UserStatusEnum } from '@/types'

/** localStorage 键 */
const STORAGE_KEY = 'ckq_session'

interface SessionStore {
  session: SessionState
  /** 登录成功后设置会话 */
  setSession: (data: { token: string; 用户标识: string; 角色: UserRole; 账号: string }) => void
  /** 退出登录清除会话 */
  logout: () => void
  /** 恢复会话（应用启动时从 localStorage 读取） */
  restore: () => void
}

/** 从 localStorage 读取会话 */
function loadSession(): SessionState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) {
      return { token: null, 用户标识: null, 角色: null, 账号: null, 状态: null }
    }
    const parsed = JSON.parse(raw) as SessionState
    return parsed
  } catch {
    return { token: null, 用户标识: null, 角色: null, 账号: null, 状态: null }
  }
}

/** 写入 localStorage */
function saveSession(session: SessionState): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(session))
  } catch {
    // 忽略存储异常
  }
}

/** 清除 localStorage */
function clearSession(): void {
  try {
    localStorage.removeItem(STORAGE_KEY)
  } catch {
    // 忽略存储异常
  }
}

/** 会话状态 Store */
export const useSessionStore = create<SessionStore>((set) => ({
  session: loadSession(),

  setSession: (data) => {
    const session: SessionState = {
      token: data.token,
      用户标识: data.用户标识,
      角色: data.角色,
      账号: data.账号,
      状态: '启用',
    }
    saveSession(session)
    set({ session })
  },

  logout: () => {
    // 调用后端退出接口（FR-05.1 销毁会话），失败不阻塞本地清除
    import('@/api/authApi')
      .then((mod) => mod.logout())
      .catch(() => {
        /* 后端退出失败不阻塞本地清除 */
      })
    clearSession()
    set({ session: { token: null, 用户标识: null, 角色: null, 账号: null, 状态: null } })
  },

  restore: () => {
    set({ session: loadSession() })
  },
}))

/** 便捷选择器：是否已登录 */
export function useIsLoggedIn(): boolean {
  return useSessionStore((s) => s.session.token !== null)
}

/** 便捷选择器：当前角色 */
export function useCurrentRole(): UserRole | null {
  return useSessionStore((s) => s.session.角色)
}

/** 便捷选择器：当前用户状态 */
export function useCurrentUserStatus(): UserStatusEnum | null {
  return useSessionStore((s) => s.session.状态)
}