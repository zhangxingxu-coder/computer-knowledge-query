/**
 * 计算机知识查询软件 — 搜索历史状态管理
 *
 * 严格遵循 design.md 第 3.1 节 与 tasks.md T-030 / FR-04.8：
 * - 去重保留最近 10 条
 * - 点击复用
 * - localStorage 持久化
 */

import { create } from 'zustand'
import type { SearchHistoryDTO } from '@/types'

/** localStorage 键 */
const STORAGE_KEY = 'ckq_search_history'
/** 最大保留条数（FR-04.8 最近 10 条） */
const MAX_HISTORY = 10

interface SearchHistoryStore {
  history: SearchHistoryDTO[]
  /** 添加搜索关键词（去重，保留最近 10 条） */
  addKeyword: (keyword: string) => void
  /** 清空搜索历史 */
  clear: () => void
  /** 从 localStorage 恢复 */
  restore: () => void
}

/** 从 localStorage 读取历史 */
function loadHistory(): SearchHistoryDTO[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return []
    const parsed = JSON.parse(raw) as SearchHistoryDTO[]
    if (!Array.isArray(parsed)) return []
    return parsed
  } catch {
    return []
  }
}

/** 写入 localStorage */
function saveHistory(history: SearchHistoryDTO[]): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(history))
  } catch {
    // 忽略存储异常
  }
}

/** 搜索历史 Store */
export const useSearchHistoryStore = create<SearchHistoryStore>((set) => ({
  history: loadHistory(),

  addKeyword: (keyword) => {
    const trimmed = keyword.trim()
    if (!trimmed) return
    const now = new Date().toISOString()
    // 去重：移除相同关键词的旧记录
    const filtered = loadHistory().filter((h) => h.关键词 !== trimmed)
    // 新记录插入头部
    const newEntry: SearchHistoryDTO = {
      记录标识: `local-${Date.now()}`,
      用户标识: null,
      关键词: trimmed,
      搜索时间: now,
    }
    const next = [newEntry, ...filtered].slice(0, MAX_HISTORY)
    saveHistory(next)
    set({ history: next })
  },

  clear: () => {
    saveHistory([])
    set({ history: [] })
  },

  restore: () => {
    set({ history: loadHistory() })
  },
}))