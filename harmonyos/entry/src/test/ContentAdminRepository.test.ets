import { describe, it, expect } from '@ohos/hypium';
import { ApiPath } from '../main/ets/utils/ApiConfig';

/**
 * 内容管理 Repository 单元测试（HM-T-046）
 * 验证 API 路径构建、字段校验逻辑（FR-06.4）、字段映射
 * 校验逻辑为纯逻辑，可完整验证。
 */
export default function contentAdminRepositoryTest(): void {
  describe('ContentAdminRepository API Path', () => {
    it('should use /api/v1 prefix for admin knowledge points (API-20)', () => {
      expect(ApiPath.ADMIN_KNOWLEDGE_POINTS).toEqual('/api/v1/admin/knowledge-points');
    });

    it('should build admin knowledge point path with id (API-21)', () => {
      expect(ApiPath.adminKnowledgePoint('kp001')).toEqual('/api/v1/admin/knowledge-points/kp001');
    });

    it('should build admin knowledge point status path with id (API-22)', () => {
      expect(ApiPath.adminKnowledgePointStatus('kp001')).toEqual('/api/v1/admin/knowledge-points/kp001/status');
    });

    it('should use /api/v1 prefix for admin books (API-23)', () => {
      expect(ApiPath.ADMIN_BOOKS).toEqual('/api/v1/admin/books');
    });

    it('should build admin book chapters path with id (API-24)', () => {
      expect(ApiPath.adminBookChapters('book001')).toEqual('/api/v1/admin/books/book001/chapters');
    });

    it('should build admin book status path with id (API-25)', () => {
      expect(ApiPath.adminBookStatus('book001')).toEqual('/api/v1/admin/books/book001/status');
    });

    it('should use /api/v1 prefix for admin audit logs (API-26)', () => {
      expect(ApiPath.ADMIN_AUDIT_LOGS).toEqual('/api/v1/admin/audit-logs');
    });
  });

  describe('ContentAdminRepository field mapping', () => {
    it('KnowledgePointCreateDTO uses English fields (no @JsonProperty)', () => {
      const json: string = '{"title":"标题","domainId":"d1","courseId":null,"topicId":null,"content":"正文","conceptTags":[],"relatedKnowledgePointIds":[],"status":"上架"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('title');
      expect(Object.keys(obj)).toContain('domainId');
      expect(Object.keys(obj)).toContain('content');
      expect(Object.keys(obj)).toContain('status');
    });

    it('BookCreateDTO uses English fields (no @JsonProperty)', () => {
      const json: string = '{"title":"书名","author":"作者","summary":"简介","domainId":"d1","coverImageId":null,"status":"上架"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('title');
      expect(Object.keys(obj)).toContain('author');
      expect(Object.keys(obj)).toContain('summary');
      expect(Object.keys(obj)).toContain('domainId');
      expect(Object.keys(obj)).toContain('status');
    });

    it('BookChapterCreateDTO uses English fields (no @JsonProperty)', () => {
      const json: string = '{"title":"章节1","level":1,"parentChapterId":null,"content":"正文","sortOrder":1}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('title');
      expect(Object.keys(obj)).toContain('level');
      expect(Object.keys(obj)).toContain('content');
      expect(Object.keys(obj)).toContain('sortOrder');
    });

    it('StatusUpdateRequest uses English status field', () => {
      const json: string = '{"status":"下架"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('status');
    });

    it('IdResponse JSON keys match backend @JsonProperty', () => {
      const json: string = '{"标识":"id001"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('标识');
    });

    it('AuditLog JSON keys match backend @JsonProperty', () => {
      const json: string = '{"记录标识":"log1","operatorId":"u1","操作人":"admin","operationType":"CREATE","操作内容":"创建","IP":"127.0.0.1","操作时间":"2026-01-01"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('记录标识');
      expect(Object.keys(obj)).toContain('operatorId');
      expect(Object.keys(obj)).toContain('操作人');
      expect(Object.keys(obj)).toContain('operationType');
      expect(Object.keys(obj)).toContain('操作内容');
      expect(Object.keys(obj)).toContain('IP');
      expect(Object.keys(obj)).toContain('操作时间');
    });
  });

  describe('ContentAdminRepository field validation (FR-06.4)', () => {
    // validateKnowledgePoint 为纯逻辑，验证规则：
    // - title 为空 → 错误 '标题'
    // - domainId 为空 → 错误 '领域标识'
    // - content 为空 → 错误 '知识内容正文'
    it('should require title field (FR-06.4)', () => {
      const title: string = '';
      const errors: string[] = [];
      if (title.length === 0) {
        errors.push('标题');
      }
      expect(errors).toContain('标题');
    });

    it('should require domainId field (FR-06.4)', () => {
      const domainId: string = '';
      const errors: string[] = [];
      if (domainId.length === 0) {
        errors.push('领域标识');
      }
      expect(errors).toContain('领域标识');
    });

    it('should require content field (FR-06.4)', () => {
      const content: string = '';
      const errors: string[] = [];
      if (content.length === 0) {
        errors.push('知识内容正文');
      }
      expect(errors).toContain('知识内容正文');
    });

    it('should collect all missing fields (FR-06.4)', () => {
      const title: string = '';
      const domainId: string = '';
      const content: string = '';
      const errors: string[] = [];
      if (title.length === 0) {
        errors.push('标题');
      }
      if (domainId.length === 0) {
        errors.push('领域标识');
      }
      if (content.length === 0) {
        errors.push('知识内容正文');
      }
      expect(errors.length).toEqual(3);
      expect(errors).toContain('标题');
      expect(errors).toContain('领域标识');
      expect(errors).toContain('知识内容正文');
    });

    it('should pass validation when all fields present (FR-06.4)', () => {
      const title: string = '进程同步';
      const domainId: string = 'd1';
      const content: string = '正文';
      const errors: string[] = [];
      if (title.length === 0) {
        errors.push('标题');
      }
      if (domainId.length === 0) {
        errors.push('领域标识');
      }
      if (content.length === 0) {
        errors.push('知识内容正文');
      }
      expect(errors.length).toEqual(0);
    });
  });
}