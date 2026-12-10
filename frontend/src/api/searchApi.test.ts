/**
 * 计算机知识查询软件 — 搜索 API 测试
 * 覆盖全文搜索、高级检索、搜索历史、推荐的查询参数构建
 */

jest.mock('./client', () => ({
  get: jest.fn(),
  post: jest.fn(),
}))

import { get } from './client'
import { search, advancedSearch, fetchSearchHistory } from './searchApi'

describe('searchApi', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  test('search 仅传 q 时构建最小查询', async () => {
    get.mockResolvedValue({ total: 1, list: [], 高亮关键词: '进程' })
    await search({ q: '进程' })
    expect(get).toHaveBeenCalledWith('/search', { q: '进程' })
  })

  test('search 传全部参数时构建完整查询', async () => {
    get.mockResolvedValue({})
    await search({ q: '进程', type: 'book_chapter', page: 1, pageSize: 10 })
    expect(get).toHaveBeenCalledWith('/search', {
      q: '进程',
      type: 'book_chapter',
      page: 1,
      pageSize: 10,
    })
  })

  test('search 忽略 undefined 的可选参数', async () => {
    get.mockResolvedValue({})
    await search({ q: '死锁' })
    expect(get).toHaveBeenCalledWith('/search', { q: '死锁' })
  })

  test('advancedSearch 构建组合条件查询', async () => {
    get.mockResolvedValue({})
    await advancedSearch({
      domainId: 'D-001',
      courseId: 'C-001',
      bookId: 'B-001',
      type: 'knowledge_point',
      q: '进程',
      page: 1,
      pageSize: 10,
    })
    expect(get).toHaveBeenCalledWith('/search/advanced', {
      domainId: 'D-001',
      courseId: 'C-001',
      bookId: 'B-001',
      type: 'knowledge_point',
      q: '进程',
      page: 1,
      pageSize: 10,
    })
  })

  test('advancedSearch 忽略未提供的参数', async () => {
    get.mockResolvedValue({})
    await advancedSearch({ q: '死锁' })
    expect(get).toHaveBeenCalledWith('/search/advanced', { q: '死锁' })
  })

  test('fetchSearchHistory 调用 GET /search/history', async () => {
    const data = { list: [] }
    get.mockResolvedValue(data)
    await expect(fetchSearchHistory()).resolves.toEqual(data)
    expect(get).toHaveBeenCalledWith('/search/history')
  })

})