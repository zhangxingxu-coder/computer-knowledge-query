/**
 * 计算机知识查询软件 — 阅读偏好状态管理
 *
 * 严格遵循 design.md 第 3.1 节 与 tasks.md T-030 / FR-03.5 / FR-03.6：
 * - 字号档位 localStorage 持久化跨会话保留，默认中档
 * - 阅读进度缓存（bookId -> chapterId）
 * - 字号档位三档：小/中/大
 */

import { create } from 'zustand'
import type { FontSizeLevel, ReadingPreference } from '@/types'

/** localStorage 键 */
const STORAGE_KEY = 'ckq_reading_preference'

/** 默认字号档位（FR-03.6 默认中档） */
const DEFAULT_FONT_SIZE: FontSizeLevel = 'medium'

/** 字号档位 -> CSS 变量值映射 */
export const FONT_SIZE_MAP: Record<FontSizeLevel, string> = {
  small: 'var(--font-size-small)',
  medium: 'var(--font-size-medium)',
  large: 'var(--font-size-large)',
}

interface ReadingPreferenceStore {
  preference: ReadingPreference
  /** 设置字号档位 */
  setFontSize: (level: FontSizeLevel) => void
  /** 记录某著作的阅读进度（bookId -> chapterId） */
  setProgress: (bookId: string, chapterId: string) => void
  /** 获取某著作的阅读进度 */
  getProgress: (bookId: string) => string | undefined
  /** 从 localStorage 恢复 */
  restore: () => void
}

/** 从 localStorage 读取偏好 */
function loadPreference(): ReadingPreference {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) {
      return { 字号档位: DEFAULT_FONT_SIZE, 进度缓存: {} }
    }
    const parsed = JSON.parse(raw) as ReadingPreference
    if (!parsed.进度缓存 || typeof parsed.进度缓存 !== 'object') {
      parsed.进度缓存 = {}
    }
    if (!parsed.字号档位) {
      parsed.字号档位 = DEFAULT_FONT_SIZE
    }
    return parsed
  } catch {
    return { 字号档位: DEFAULT_FONT_SIZE, 进度缓存: {} }
  }
}

/** 写入 localStorage */
function savePreference(preference: ReadingPreference): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(preference))
  } catch {
    // 忽略存储异常
  }
}

/** 阅读偏好 Store */
export const useReadingPreferenceStore = create<ReadingPreferenceStore>((set, get) => ({
  preference: loadPreference(),

  setFontSize: (level) => {
    const next = { ...loadPreference(), 字号档位: level }
    savePreference(next)
    set({ preference: next })
  },

  setProgress: (bookId, chapterId) => {
    const current = loadPreference()
    const next: ReadingPreference = {
      ...current,
      进度缓存: { ...current.进度缓存, [bookId]: chapterId },
    }
    savePreference(next)
    set({ preference: next })
  },

  getProgress: (bookId) => {
    return get().preference.进度缓存[bookId]
  },

  restore: () => {
    set({ preference: loadPreference() })
  },
}))

/** 便捷选择器：当前字号档位 */
export function useFontSizeLevel(): FontSizeLevel {
  return useReadingPreferenceStore((s) => s.preference.字号档位)
}

/** 便捷选择器：当前字号 CSS 值 */
export function useFontSizeCss(): string {
  const level = useReadingPreferenceStore((s) => s.preference.字号档位)
  return FONT_SIZE_MAP[level]
}