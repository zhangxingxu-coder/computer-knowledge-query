/**
 * 计算机知识查询软件 — 领域知识 API 测试
 * 覆盖领域列表、领域详情、主题树、知识点详情的 URL 与响应
 */

jest.mock('./client', () => ({
  get: jest.fn(),
  post: jest.fn(),
  put: jest.fn(),
  patch: jest.fn(),
}))

import { get } from './client'
import {
  fetchDomains,
  fetchDomainDetail,
  fetchDomainTopics,
  fetchKnowledgePointDetail,
} from './domainApi'

describe('domainApi', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  test('fetchDomains 调用 GET /domains', async () => {
    const data = { total: 8, list: [] }
    get.mockResolvedValue(data)
    await expect(fetchDomains()).resolves.toEqual(data)
    expect(get).toHaveBeenCalledWith('/domains')
  })

  test('fetchDomainDetail 调用 GET /domains/:id', async () => {
    const data = { 领域标识: 'D-001', 领域名称: '操作系统' }
    get.mockResolvedValue(data)
    await expect(fetchDomainDetail('D-001')).resolves.toEqual(data)
    expect(get).toHaveBeenCalledWith('/domains/D-001')
  })

  test('fetchDomainTopics 调用 GET /domains/:id/topics', async () => {
    const data = []
    get.mockResolvedValue(data)
    await expect(fetchDomainTopics('D-001')).resolves.toEqual(data)
    expect(get).toHaveBeenCalledWith('/domains/D-001/topics')
  })

  test('fetchKnowledgePointDetail 调用 GET /knowledge-points/:id', async () => {
    const data = { 知识点标识: 'KP-001', 知识点标题: '进程同步' }
    get.mockResolvedValue(data)
    await expect(fetchKnowledgePointDetail('KP-001')).resolves.toEqual(data)
    expect(get).toHaveBeenCalledWith('/knowledge-points/KP-001')
  })

  test('fetchDomainDetail 对 id 进行编码', async () => {
    get.mockResolvedValue({})
    await fetchDomainDetail('a/b')
    expect(get).toHaveBeenCalledWith('/domains/a%2Fb')
  })
})