/**
 * 路由配置与路由名称常量
 * 定义 16 个页面的路由名称与目标组件映射
 * 路径与 design.md §10.1 页面清单一致
 */

/**
 * 路由名称常量
 */
export class RouteName {
  static readonly HOME: string = 'HomePage';
  static readonly DOMAIN_LIST: string = 'DomainListPage';
  static readonly DOMAIN_TREE: string = 'DomainTreePage';
  static readonly KNOWLEDGE_POINT_DETAIL: string = 'KnowledgePointDetailPage';
  static readonly MAJOR_LIST: string = 'MajorListPage';
  static readonly COURSE_LIST: string = 'CourseListPage';
  static readonly COURSE_CHAPTER: string = 'CourseChapterPage';
  static readonly COURSE_SEARCH: string = 'CourseSearchPage';
  static readonly BOOK_LIST: string = 'BookListPage';
  static readonly BOOK_DETAIL: string = 'BookDetailPage';
  static readonly BOOK_READER: string = 'BookReaderPage';
  static readonly SEARCH_RESULT: string = 'SearchResultPage';
  static readonly ADVANCED_SEARCH: string = 'AdvancedSearchPage';
  static readonly LOGIN: string = 'LoginPage';
  static readonly CONTENT_ADMIN: string = 'ContentAdminPage';
  static readonly KNOWLEDGE_POINT_EDIT: string = 'KnowledgePointEditPage';
  static readonly BOOK_EDIT: string = 'BookEditPage';
  static readonly AUDIT_LOG: string = 'AuditLogPage';
  static readonly USER_MANAGER: string = 'UserManagerPage';
}

/**
 * 路由参数接口
 */
export interface RouteParams {
  /** 领域标识 */
  domainId?: string;
  /** 主题标识 */
  topicId?: string;
  /** 知识点标识 */
  knowledgePointId?: string;
  /** 专业标识 */
  majorId?: string;
  /** 课程标识 */
  courseId?: string;
  /** 著作标识 */
  bookId?: string;
  /** 章节标识 */
  chapterId?: string;
  /** 搜索关键词 */
  q?: string;
  /** 内容类型筛选 */
  type?: string;
  /** 登录后返回路径 */
  redirect?: string;

}

/**
 * 路由工具类
 * 封装 NavPathStack 页面跳转/返回/替换操作
 */
export class RouterUtil {
  private static stack: NavPathStack | null = null;

  static setStack(stack: NavPathStack): void {
    RouterUtil.stack = stack;
  }

  static getStack(): NavPathStack | null {
    return RouterUtil.stack;
  }

  /**
   * 跳转至指定页面
   */
  static push(name: string, params?: RouteParams): void {
    if (RouterUtil.stack !== null) {
      RouterUtil.stack.pushPath({ name: name, param: params });
    }
  }

  /**
   * 返回上一页
   */
  static pop(): void {
    if (RouterUtil.stack !== null) {
      RouterUtil.stack.pop();
    }
  }

  /**
   * 替换当前页面
   */
  static replace(name: string, params?: RouteParams): void {
    if (RouterUtil.stack !== null) {
      RouterUtil.stack.replacePath({ name: name, param: params });
    }
  }

  /**
   * 返回至指定页面
   */
  static popToName(name: string): void {
    if (RouterUtil.stack !== null) {
      RouterUtil.stack.popToName(name);
    }
  }

  /**
   * 清空栈并跳转
   */
  static clearAndPush(name: string, params?: RouteParams): void {
    if (RouterUtil.stack !== null) {
      RouterUtil.stack.clear();
      RouterUtil.stack.pushPath({ name: name, param: params });
    }
  }
}