/**
 * API 常量与基础配置
 * 所有 API 调用路径以 /api/v1/ 前缀（NFR-04.4）
 */
export class ApiConfig {
  /** 后端基础地址（强制 HTTPS，NFR-03.1） */
  static readonly BASE_URL: string = 'https://api.ckq.example.com';
  /** API 版本前缀 */
  static readonly API_PREFIX: string = '/api/v1';
  /** 连接超时 10s（NFR-01.5） */
  static readonly CONNECT_TIMEOUT: number = 10000;
  /** 读取超时 30s（NFR-01.5） */
  static readonly READ_TIMEOUT: number = 30000;
  /** 最大重试次数 3（NFR-02.2） */
  static readonly MAX_RETRY: number = 3;
  /** 重试退避基数 1s */
  static readonly RETRY_BASE_MS: number = 1000;
}

/**
 * 完整 API 路径构建
 */
export class ApiPath {

  // 领域知识模块（API-01~04）
  static readonly DOMAINS: string = ApiConfig.API_PREFIX + '/domains';
  static domain(domainId: string): string { return ApiConfig.API_PREFIX + '/domains/' + domainId; }
  static domainTopics(domainId: string): string { return ApiConfig.API_PREFIX + '/domains/' + domainId + '/topics'; }
  static knowledgePoint(knowledgePointId: string): string { return ApiConfig.API_PREFIX + '/knowledge-points/' + knowledgePointId; }

  // 课程模块（API-05~08）
  static readonly MAJORS: string = ApiConfig.API_PREFIX + '/majors';
  static majorCourses(majorId: string): string { return ApiConfig.API_PREFIX + '/majors/' + majorId + '/courses'; }
  static course(courseId: string): string { return ApiConfig.API_PREFIX + '/courses/' + courseId; }
  static courseSearch(courseId: string): string { return ApiConfig.API_PREFIX + '/courses/' + courseId + '/search'; }

  // 著作阅读模块（API-09~13）
  static readonly BOOKS: string = ApiConfig.API_PREFIX + '/books';
  static book(bookId: string): string { return ApiConfig.API_PREFIX + '/books/' + bookId; }
  static bookChapter(bookId: string, chapterId: string): string { return ApiConfig.API_PREFIX + '/books/' + bookId + '/chapters/' + chapterId; }
  static readingProgress(bookId: string): string { return ApiConfig.API_PREFIX + '/reading-progress/' + bookId; }

  // 搜索模块（API-14~16）
  static readonly SEARCH: string = ApiConfig.API_PREFIX + '/search';
  static readonly SEARCH_ADVANCED: string = ApiConfig.API_PREFIX + '/search/advanced';
  static readonly SEARCH_HISTORY: string = ApiConfig.API_PREFIX + '/search/history';

  // 认证模块（API-17~19）
  static readonly AUTH_LOGIN: string = ApiConfig.API_PREFIX + '/auth/login';
  static readonly AUTH_LOGOUT: string = ApiConfig.API_PREFIX + '/auth/logout';
  static readonly AUTH_SESSION: string = ApiConfig.API_PREFIX + '/auth/session';

  // 内容管理模块（API-20~26）
  static readonly ADMIN_KNOWLEDGE_POINTS: string = ApiConfig.API_PREFIX + '/admin/knowledge-points';
  static adminKnowledgePoint(knowledgePointId: string): string { return ApiConfig.API_PREFIX + '/admin/knowledge-points/' + knowledgePointId; }
  static adminKnowledgePointStatus(knowledgePointId: string): string { return ApiConfig.API_PREFIX + '/admin/knowledge-points/' + knowledgePointId + '/status'; }
  static readonly ADMIN_BOOKS: string = ApiConfig.API_PREFIX + '/admin/books';
  static adminBook(bookId: string): string { return ApiConfig.API_PREFIX + '/admin/books/' + bookId; }
  static adminBookChapters(bookId: string): string { return ApiConfig.API_PREFIX + '/admin/books/' + bookId + '/chapters'; }
  static adminBookStatus(bookId: string): string { return ApiConfig.API_PREFIX + '/admin/books/' + bookId + '/status'; }
  static readonly ADMIN_AUDIT_LOGS: string = ApiConfig.API_PREFIX + '/admin/audit-logs';

  // 用户管理模块（API-27~29）
  static readonly ADMIN_USERS: string = ApiConfig.API_PREFIX + '/admin/users';
  static adminUser(userId: string): string { return ApiConfig.API_PREFIX + '/admin/users/' + userId; }
  static adminUserStatus(userId: string): string { return ApiConfig.API_PREFIX + '/admin/users/' + userId + '/status'; }
}
