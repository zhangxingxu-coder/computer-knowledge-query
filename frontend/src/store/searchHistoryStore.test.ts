/**
 * 计算机知识查询软件 — 搜索历史 Store 测试
 * 覆盖添加（去重/置顶/截断 10 条）、清空、恢复、持久化
 */

import { useSearchHistoryStore } from './searchHistoryStore'

describe('searchHistoryStore', () => {
  beforeEach(() => {
    localStorage.clear()
    useSearchHistoryStore.setState({ history: [] })
  })

  test('初始历史为空', () => {
    expect(useSearchHistoryStore.getState().history).toEqual([])
  })

  test('addKeyword 添加关键词到头部', () => {
    useSearchHistoryStore.getState().addKeyword('死锁')
    const history = useSearchHistoryStore.getState().history
    expect(history).toHaveLength(1)
    expect(history[0].关键词).toBe('死锁')
  })

  test('addKeyword 去重并置顶', () => {
    useSearchHistoryStore.getState().addKeyword('死锁')
    useSearchHistoryStore.getState().addKeyword('进程')
    useSearchHistoryStore.getState().addKeyword('死锁')
    const history = useSearchHistoryStore.getState().history
    expect(history).toHaveLength(2)
    expect(history[0].关键词).toBe('死锁')
    expect(history[1].关键词).toBe('进程')
  })

  test('addKeyword 截断至最近 10 条', () => {
    for (let i = 1; i <= 11; i++) {
      useSearchHistoryStore.getState().addKeyword('k' + i)
    }
    const history = useSearchHistoryStore.getState().history
    expect(history).toHaveLength(10)
    expect(history[0].关键词).toBe('k11')
    expect(history[9].关键词).toBe('k2')
  })

  test('addKeyword 忽略空白关键词', () => {
    useSearchHistoryStore.getState().addKeyword('   ')
    expect(useSearchHistoryStore.getState().history).toHaveLength(0)
  })

  test('addKeyword 持久化到 localStorage', () => {
    useSearchHistoryStore.getState().addKeyword('死锁')
    const raw = localStorage.getItem('ckq_search_history')
    expect(raw).toContain('死锁')
  })

  test('clear 清空历史与 localStorage', () => {
    useSearchHistoryStore.getState().addKeyword('死锁')
    useSearchHistoryStore.getState().clear()
    expect(useSearchHistoryStore.getState().history).toHaveLength(0)
    expect(localStorage.getItem('ckq_search_history')).toBe('[]')
  })

  test('restore 从 localStorage 恢复', () => {
    localStorage.setItem(
      'ckq_search_history',
      JSON.stringify([{ 记录标识: 'H1', 用户标识: null, 关键词: '恢复', 搜索时间: '2026' }]),
    )
    useSearchHistoryStore.getState().restore()
    expect(useSearchHistoryStore.getState().history[0].关键词).toBe('恢复')
  })
})