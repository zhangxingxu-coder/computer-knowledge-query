/**
 * 计算机知识查询软件 — 内容管理 / 用户管理 API
 *
 * 严格遵循 design.md 第 6.2.6/6.2.7 节接口清单（FR-06/FR-05）
 */

import { post, put, patch, get } from './client'
import type {
  KnowledgePointCreateDTO,
  KnowledgePointUpdateDTO,
  StatusUpdateRequest,
  SuccessResponse,
  IdResponse,
  BookCreateDTO,
  BookChapterCreateDTO,
  AuditLogDTO,
  UserDTO,
  UserCreateRequest,
  PageResponse,
} from '@/types'

/* =========================================================================
 * 内容管理（design.md 6.2.6 / FR-06，需内容管理员权限）
 * ========================================================================= */

/**
 * POST /api/v1/admin/knowledge-points — 知识点录入
 * 字段完整性校验后保存（FR-06.1/FR-06.4）
 */
export function createKnowledgePoint(
  data: KnowledgePointCreateDTO,
): Promise<IdResponse> {
  return post<IdResponse>('/admin/knowledge-points', data)
}

/**
 * PUT /api/v1/admin/knowledge-points/{knowledgePointId} — 知识点编辑
 * 保存更新并刷新更新时间（FR-06.2）
 */
export function updateKnowledgePoint(
  knowledgePointId: string,
  data: KnowledgePointUpdateDTO,
): Promise<SuccessResponse> {
  return put<SuccessResponse>(`/admin/knowledge-points/${encodeURIComponent(knowledgePointId)}`, data)
}

/**
 * PATCH /api/v1/admin/knowledge-points/{knowledgePointId}/status — 知识点上下架
 * FR-06.3
 */
export function updateKnowledgePointStatus(
  knowledgePointId: string,
  req: StatusUpdateRequest,
): Promise<SuccessResponse> {
  return patch<SuccessResponse>(
    `/admin/knowledge-points/${encodeURIComponent(knowledgePointId)}/status`,
    req,
  )
}

/**
 * POST /api/v1/admin/books — 著作录入
 */
export function createBook(data: BookCreateDTO): Promise<IdResponse> {
  return post<IdResponse>('/admin/books', data)
}

/**
 * PATCH /api/v1/admin/books/{bookId}/status — 著作上下架
 * FR-06.3
 */
export function updateBookStatus(
  bookId: string,
  req: StatusUpdateRequest,
): Promise<SuccessResponse> {
  return patch<SuccessResponse>(
    `/admin/books/${encodeURIComponent(bookId)}/status`,
    req,
  )
}

/**
 * POST /api/v1/admin/books/{bookId}/chapters — 章节录入
 */
export function createBookChapter(
  bookId: string,
  data: BookChapterCreateDTO,
): Promise<IdResponse> {
  return post<IdResponse>(
    `/admin/books/${encodeURIComponent(bookId)}/chapters`,
    data,
  )
}

/**
 * GET /api/v1/admin/audit-logs — 审计日志查询
 * 需系统管理员权限（NFR-03.4）
 */
export function fetchAuditLogs(params?: { page?: number; pageSize?: number }): Promise<PageResponse<AuditLogDTO>> {
  const query: Record<string, unknown> = {}
  if (params?.page !== undefined) query.page = params.page
  if (params?.pageSize !== undefined) query.pageSize = params.pageSize
  return get<PageResponse<AuditLogDTO>>('/admin/audit-logs', query)
}

/* =========================================================================
 * 用户管理（design.md 6.2.7 / FR-05，需系统管理员权限）
 * ========================================================================= */

/**
 * GET /api/v1/admin/users — 用户列表
 */
export function fetchUsers(params?: { page?: number; pageSize?: number }): Promise<PageResponse<UserDTO>> {
  const query: Record<string, unknown> = {}
  if (params?.page !== undefined) query.page = params.page
  if (params?.pageSize !== undefined) query.pageSize = params.pageSize
  return get<PageResponse<UserDTO>>('/admin/users', query)
}

/**
 * POST /api/v1/admin/users — 创建用户
 */
export function createUser(data: UserCreateRequest): Promise<IdResponse> {
  return post<IdResponse>('/admin/users', data)
}

/**
 * PATCH /api/v1/admin/users/{userId}/status — 用户启用/禁用
 */
export function updateUserStatus(
  userId: string,
  req: { 状态: '启用' | '禁用' },
): Promise<SuccessResponse> {
  return patch<SuccessResponse>(
    `/admin/users/${encodeURIComponent(userId)}/status`,
    req,
  )
}