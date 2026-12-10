/**
 * 计算机知识查询软件 — 著作阅读 API
 *
 * 严格遵循 design.md 第 6.2.3 节接口清单（FR-03）
 */

import { get, put } from './client'
import type {
  BookDTO,
  BookDetailDTO,
  ChapterContentDTO,
  ReadingProgressDTO,
  ReadingProgressUpdateRequest,
  ReadingProgressUpdateResponse,
  PageResponse,
} from '@/types'

/**
 * GET /api/v1/books — 著作列表
 * 返回 ≥10 本著作（FR-03.1）
 * @param domainId 可选领域筛选
 */
export function fetchBooks(params?: {
  domainId?: string
  page?: number
  pageSize?: number
}): Promise<PageResponse<BookDTO>> {
  const query: Record<string, unknown> = {}
  if (params?.domainId) query.domainId = params.domainId
  if (params?.page !== undefined) query.page = params.page
  if (params?.pageSize !== undefined) query.pageSize = params.pageSize
  return get<PageResponse<BookDTO>>('/books', query)
}

/**
 * GET /api/v1/books/{bookId} — 著作信息
 * 返回书名、作者、简介、领域分类、目录结构；不存在返回 404"著作不存在"（FR-03.2/FR-03.7）
 */
export function fetchBookDetail(bookId: string): Promise<BookDetailDTO> {
  return get<BookDetailDTO>(`/books/${encodeURIComponent(bookId)}`)
}

/**
 * GET /api/v1/books/{bookId}/chapters/{chapterId} — 章节内容
 * 返回章节正文，含高亮关键词片段；章节不存在返回 404"章节不存在"（FR-03.3/FR-03.8/FR-04.5）
 * @param q 可选高亮关键词
 */
export function fetchChapterContent(
  bookId: string,
  chapterId: string,
  q?: string,
): Promise<ChapterContentDTO> {
  const params: Record<string, unknown> = {}
  if (q) params.q = q
  return get<ChapterContentDTO>(
    `/books/${encodeURIComponent(bookId)}/chapters/${encodeURIComponent(chapterId)}`,
    params,
  )
}

/**
 * GET /api/v1/reading-progress/{bookId} — 阅读进度查询
 * 返回用户该著作最后阅读章节位置（FR-03.5，需登录）
 */
export function fetchReadingProgress(bookId: string): Promise<ReadingProgressDTO> {
  return get<ReadingProgressDTO>(`/reading-progress/${encodeURIComponent(bookId)}`)
}

/**
 * PUT /api/v1/reading-progress/{bookId} — 阅读进度更新
 * 记录/更新用户该著作最后阅读章节（FR-03.5，需登录）
 */
export function updateReadingProgress(
  bookId: string,
  body: ReadingProgressUpdateRequest,
): Promise<ReadingProgressUpdateResponse> {
  return put<ReadingProgressUpdateResponse>(
    `/reading-progress/${encodeURIComponent(bookId)}`,
    body,
  )
}