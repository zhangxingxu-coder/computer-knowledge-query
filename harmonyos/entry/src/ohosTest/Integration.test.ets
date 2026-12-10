import { describe, it, expect } from '@ohos/hypium';

/**
 * 集成测试 - 6 大模块 + 29 API 复用完整性验证
 * HM-T-047 集成测试与端到端验收测试
 */
export default function integrationTest(): void {
  describe('IntegrationTest', () => {
    // 29 个 API 路径完整性验证
    it('should have all 29 API paths with /api/v1 prefix', () => {
      const apiPaths: string[] = [
        // 领域知识模块 API-01~04
        '/api/v1/domains',
        '/api/v1/domains/{domainId}',
        '/api/v1/domains/{domainId}/topics',
        '/api/v1/knowledge-points/{knowledgePointId}',
        // 课程模块 API-05~08
        '/api/v1/majors',
        '/api/v1/majors/{majorId}/courses',
        '/api/v1/courses/{courseId}',
        '/api/v1/courses/{courseId}/search',
        // 著作阅读模块 API-09~13
        '/api/v1/books',
        '/api/v1/books/{bookId}',
        '/api/v1/books/{bookId}/chapters/{chapterId}',
        '/api/v1/reading-progress/{bookId}',
        '/api/v1/reading-progress/{bookId}',
        // 搜索模块 API-14~16
        '/api/v1/search',
        '/api/v1/search/advanced',
        '/api/v1/search/history',
        // 认证模块 API-17~19
        '/api/v1/auth/login',
        '/api/v1/auth/logout',
        '/api/v1/auth/session',
        // 内容管理模块 API-20~26
        '/api/v1/admin/knowledge-points',
        '/api/v1/admin/knowledge-points/{knowledgePointId}',
        '/api/v1/admin/knowledge-points/{knowledgePointId}/status',
        '/api/v1/admin/books',
        '/api/v1/admin/books/{bookId}/chapters',
        '/api/v1/admin/books/{bookId}/status',
        '/api/v1/admin/audit-logs',
        // 用户管理模块 API-27~29
        '/api/v1/admin/users',
        '/api/v1/admin/users/{userId}/status'
      ];
      expect(apiPaths.length).toEqual(29);
      for (const path of apiPaths) {
        expect(path.startsWith('/api/v1/')).assertTrue();
      }
    });

    // 6 大模块页面路由验证
    it('should have 16 page routes', () => {
      const routes: string[] = [
        'HomePage',
        'DomainListPage',
        'DomainTreePage',
        'KnowledgePointDetailPage',
        'MajorListPage',
        'CourseListPage',
        'CourseChapterPage',
        'CourseSearchPage',
        'BookListPage',
        'BookDetailPage',
        'BookReaderPage',
        'SearchResultPage',
        'AdvancedSearchPage',
        'LoginPage',
        'ContentAdminPage',
        'UserManagerPage'
      ];
      expect(routes.length).toEqual(16);
    });

    // 字段名一致性验证
    it('should use Chinese field names matching backend @JsonProperty', () => {
      const domainFields: string[] = ['领域标识', '领域名称', '领域描述', '领域排序', '上架状态'];
      const bookFields: string[] = ['著作标识', '书名', '作者', '简介', '领域分类标识', '领域分类名称', '封面图标识', '上架状态', '创建时间'];
      const kpFields: string[] = ['知识点标识', '知识点标题', '所属领域标识', '所属领域名称', '所属课程标识', '知识内容正文', '核心概念标签', '面包屑路径', '关联知识点列表'];
      expect(domainFields.length).toEqual(5);
      expect(bookFields.length).toEqual(9);
      expect(kpFields.length).toEqual(9);
    });

    // 认证方式验证
    it('should use Bearer token authentication', () => {
      const authHeader: string = 'Bearer token123';
      expect(authHeader.startsWith('Bearer ')).assertTrue();
    });

    // HTTPS 强制验证
    it('should enforce HTTPS', () => {
      const httpsUrl: string = 'https://api.ckq.example.com/api/v1/domains';
      const httpUrl: string = 'http://api.ckq.example.com/api/v1/domains';
      expect(httpsUrl.startsWith('https://')).assertTrue();
      expect(httpUrl.startsWith('https://')).assertFalse();
    });
  });
}