import { RouterUtil, RouteName } from '../router/RouterConfig'
import { HomePage } from './HomePage'
import { DomainListPage } from './DomainListPage'
import { DomainTreePage } from './DomainTreePage'
import { KnowledgePointDetailPage } from './KnowledgePointDetailPage'
import { MajorListPage } from './MajorListPage'
import { CourseListPage } from './CourseListPage'
import { CourseChapterPage } from './CourseChapterPage'
import { CourseSearchPage } from './CourseSearchPage'
import { BookListPage } from './BookListPage'
import { BookDetailPage } from './BookDetailPage'
import { BookReaderPage } from './BookReaderPage'
import { SearchResultPage } from './SearchResultPage'
import { AdvancedSearchPage } from './AdvancedSearchPage'
import { LoginPage } from './LoginPage'
import { ContentAdminPage } from './ContentAdminPage'
import { KnowledgePointEditPage } from './KnowledgePointEditPage'
import { BookEditPage } from './BookEditPage'
import { AuditLogPage } from './AuditLogPage'
import { UserManagerPage } from './UserManagerPage'

/**
 * 导航入口页面（B-01 修复）
 * 包含 Navigation 组件 + NavPathStack + navDestination 路由映射
 * EntryAbility 加载此页面，RouterUtil.setStack 设置 NavPathStack
 */
@Entry
@Component
export struct MainPage {
  private navPathStack: NavPathStack = RouterUtil.getStack() ?? new NavPathStack()

  @Builder
  PageMap(name: string) {
    if (name === RouteName.HOME) {
      HomePage()
    } else if (name === RouteName.DOMAIN_LIST) {
      DomainListPage()
    } else if (name === RouteName.DOMAIN_TREE) {
      DomainTreePage()
    } else if (name === RouteName.KNOWLEDGE_POINT_DETAIL) {
      KnowledgePointDetailPage()
    } else if (name === RouteName.MAJOR_LIST) {
      MajorListPage()
    } else if (name === RouteName.COURSE_LIST) {
      CourseListPage()
    } else if (name === RouteName.COURSE_CHAPTER) {
      CourseChapterPage()
    } else if (name === RouteName.COURSE_SEARCH) {
      CourseSearchPage()
    } else if (name === RouteName.BOOK_LIST) {
      BookListPage()
    } else if (name === RouteName.BOOK_DETAIL) {
      BookDetailPage()
    } else if (name === RouteName.BOOK_READER) {
      BookReaderPage()
    } else if (name === RouteName.SEARCH_RESULT) {
      SearchResultPage()
    } else if (name === RouteName.ADVANCED_SEARCH) {
      AdvancedSearchPage()
    } else if (name === RouteName.LOGIN) {
      LoginPage()
    } else if (name === RouteName.CONTENT_ADMIN) {
      ContentAdminPage()
    } else if (name === RouteName.KNOWLEDGE_POINT_EDIT) {
      KnowledgePointEditPage()
    } else if (name === RouteName.BOOK_EDIT) {
      BookEditPage()
    } else if (name === RouteName.AUDIT_LOG) {
      AuditLogPage()
    } else if (name === RouteName.USER_MANAGER) {
      UserManagerPage()
    }
  }

  build() {
    Navigation(this.navPathStack) {
      HomePage()
    }
    .navDestination(this.PageMap)
    .mode(NavigationMode.Stack)
  }
}