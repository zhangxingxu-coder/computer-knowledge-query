/**
 * 计算机知识查询软件 — 领域知识 API
 *
 * 严格遵循 design.md 第 6.2.1 节接口清单（FR-01）
 */

import { get } from './client'
import type {
  DomainDTO,
  KnowledgeTopicNode,
  KnowledgePointDetailDTO,
  PageResponse,
} from '@/types'

/**
 * GET /api/v1/domains — 领域列表
 * 返回所有上架领域（FR-01.1）
 */
export function fetchDomains(): Promise<PageResponse<DomainDTO>> {
  return get<PageResponse<DomainDTO>>('/domains')
}

/**
 * GET /api/v1/domains/{domainId} — 领域详情
 * 不存在返回 404"领域不存在"（FR-01.6）
 */
export function fetchDomainDetail(domainId: string): Promise<DomainDTO> {
  return get<DomainDTO>(`/domains/${encodeURIComponent(domainId)}`)
}

/**
 * GET /api/v1/domains/{domainId}/topics — 领域知识主题树
 * 返回领域下知识主题层级树（FR-01.2）
 */
export function fetchDomainTopics(domainId: string): Promise<KnowledgeTopicNode[]> {
  return get<KnowledgeTopicNode[]>(`/domains/${encodeURIComponent(domainId)}/topics`)
}

/**
 * GET /api/v1/knowledge-points/{knowledgePointId} — 知识点详情
 * 返回定义、核心概念、原理与示例，含面包屑路径与关联推荐（FR-01.3/FR-01.4/FR-01.5）
 */
export function fetchKnowledgePointDetail(
  knowledgePointId: string,
): Promise<KnowledgePointDetailDTO> {
  return get<KnowledgePointDetailDTO>(
    `/knowledge-points/${encodeURIComponent(knowledgePointId)}`,
  )
}