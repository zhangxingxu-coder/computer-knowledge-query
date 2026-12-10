import { HttpClientService } from '../services/HttpClientService';
import { ApiPath } from '../utils/ApiConfig';
import { KnowledgePointCreateDTO, KnowledgePointUpdateDTO } from '../models/KnowledgePointCreateDTO';
import { BookCreateDTO, BookChapterCreateDTO, StatusUpdateRequest } from '../models/BookCreateDTO';
import { IdResponse, SuccessResponse } from '../models/SessionDTO';
import { AuditLog } from '../models/AuditLog';
import { Logger } from '../utils/Logger';

const MODULE: string = 'ContentAdminRepository';

/**
 * 内容管理 Repository
 * 封装 API-20~API-26 调用 + 字段校验逻辑 + 上下架状态更新
 */
export class ContentAdminRepository {
  /**
   * API-20: 知识点录入
   * POST /api/v1/admin/knowledge-points
   */
  static async createKnowledgePoint(dto: KnowledgePointCreateDTO): Promise<IdResponse> {
    return await HttpClientService.post<IdResponse>(ApiPath.ADMIN_KNOWLEDGE_POINTS, dto, true);
  }

  /**
   * API-21: 知识点编辑
   * PUT /api/v1/admin/knowledge-points/{knowledgePointId}
   */
  static async updateKnowledgePoint(knowledgePointId: string, dto: KnowledgePointUpdateDTO): Promise<SuccessResponse> {
    return await HttpClientService.put<SuccessResponse>(ApiPath.adminKnowledgePoint(knowledgePointId), dto, true);
  }

  /**
   * API-22: 知识点上下架
   * PATCH /api/v1/admin/knowledge-points/{knowledgePointId}/status { 上架状态 }
   */
  static async toggleKnowledgePointStatus(knowledgePointId: string, status: string): Promise<SuccessResponse> {
    const body: StatusUpdateRequest = { status: status };
    return await HttpClientService.patch<SuccessResponse>(ApiPath.adminKnowledgePointStatus(knowledgePointId), body, true);
  }

  /**
   * API-23: 著作录入
   * POST /api/v1/admin/books
   */
  static async createBook(dto: BookCreateDTO): Promise<IdResponse> {
    return await HttpClientService.post<IdResponse>(ApiPath.ADMIN_BOOKS, dto, true);
  }

  /**
   * API-24: 章节录入
   * POST /api/v1/admin/books/{bookId}/chapters
   */
  static async createChapter(bookId: string, dto: BookChapterCreateDTO): Promise<SuccessResponse> {
    return await HttpClientService.post<SuccessResponse>(ApiPath.adminBookChapters(bookId), dto, true);
  }

  /**
   * API-25: 著作上下架
   * PATCH /api/v1/admin/books/{bookId}/status { 上架状态 }
   */
  static async toggleBookStatus(bookId: string, status: string): Promise<SuccessResponse> {
    const body: StatusUpdateRequest = { status: status };
    return await HttpClientService.patch<SuccessResponse>(ApiPath.adminBookStatus(bookId), body, true);
  }

  /**
   * API-26: 审计日志查询
   * GET /api/v1/admin/audit-logs
   */
  static async getAuditLogs(): Promise<AuditLog[]> {
    return await HttpClientService.get<AuditLog[]>(ApiPath.ADMIN_AUDIT_LOGS, '?page=1&pageSize=100', true);
  }

  /**
   * 字段完整性校验（FR-06.4）
   */
  static validateKnowledgePoint(dto: KnowledgePointCreateDTO): string[] {
    const errors: string[] = [];
    if (dto.title.length === 0) {
      errors.push('标题');
    }
    if (dto.domainId.length === 0) {
      errors.push('领域标识');
    }
    if (dto.content.length === 0) {
      errors.push('知识内容正文');
    }
    return errors;
  }
}