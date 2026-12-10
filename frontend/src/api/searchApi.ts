/**
 * 计算机知识查询软件 — 搜索 API
 *
 * 严格遵循 design.md 第 6.2.4 节接口清单（FR-04）
 */

import { get } from './client'
import type {
  SearchResultDTO,
  SearchHistoryResponse,

  SearchContentType,
} from '@/types'

/** 全文搜索参数 */
export interface SearchParams {
  /** 关键词 */
  q: string
  /** 可选类型筛选：knowledge_point/course/book_chapter（FR-04.3） */
  type?: SearchContentType
  page?: number
  pageSize?: number
}

/**
 * GET /api/v1/search — 全文搜索
 * 在知识内容与著作章节范围全文检索，按相关度排序（FR-04.1/FR-04.2）
 */
export function search(params: SearchParams): Promise<SearchResultDTO> {
  const query: Record<string, unknown> = { q: params.q }
  if (params.type) query.type = params.type
  if (params.page !== undefined) query.page = params.page
  if (params.pageSize !== undefined) query.pageSize = params.pageSize
  return get<SearchResultDTO>('/search', query)
}

/**
 * GET /api/v1/search/advanced — 高级检索
 * 按领域/课程/著作/类型组合条件检索（FR-04.4）
 */
export interface AdvancedSearchParams {
  q?: string
  domainId?: string
  courseId?: string
  bookId?: string
  type?: SearchContentType
  page?: number
  pageSize?: number
}

export function advancedSearch(params: AdvancedSearchParams): Promise<SearchResultDTO> {
  const query: Record<string, unknown> = {}
  if (params.q) query.q = params.q
  if (params.domainId) query.domainId = params.domainId
  if (params.courseId) query.courseId = params.courseId
  if (params.bookId) query.bookId = params.bookId
  if (params.type) query.type = params.type
  if (params.page !== undefined) query.page = params.page
  if (params.pageSize !== undefined) query.pageSize = params.pageSize
  return get<SearchResultDTO>('/search/advanced', query)
}

/**
 * GET /api/v1/search/history — 搜索历史
 * 返回最近 10 条搜索历史（FR-04.8）
 */
export function fetchSearchHistory(): Promise<SearchHistoryResponse> {
  return get<SearchHistoryResponse>('/search/history')
}
