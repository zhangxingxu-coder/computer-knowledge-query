package com.ckq.mobile.navigation

/**
 * 路由名称定义（与 design.md §10.2 页面清单一致，共 19 个页面）。
 */
object Routes {
    const val HOME = "home"
    const val DOMAIN_LIST = "domainList"
    const val DOMAIN_TREE = "domainTree/{domainId}"
    const val KNOWLEDGE_POINT_DETAIL = "knowledgePointDetail/{knowledgePointId}"
    const val MAJOR_LIST = "majorList"
    const val COURSE_LIST = "courseList/{majorId}"
    const val COURSE_CHAPTER = "courseChapter/{courseId}"
    const val COURSE_SEARCH = "courseSearch/{courseId}"
    const val BOOK_LIST = "bookList"
    const val BOOK_DETAIL = "bookDetail/{bookId}"
    const val BOOK_READER = "bookReader/{bookId}/{chapterId}"
    const val SEARCH_RESULT = "searchResult"
    const val ADVANCED_SEARCH = "advancedSearch"
    const val LOGIN = "login"
    const val CONTENT_ADMIN = "contentAdmin"
    const val KNOWLEDGE_POINT_EDIT = "knowledgePointEdit"
    const val BOOK_EDIT = "bookEdit"
    const val AUDIT_LOG = "auditLog"
    const val USER_MANAGER = "userManager"
}

/**
 * 路由参数键名。
 */
object RouteKeys {
    const val DOMAIN_ID = "domainId"
    const val KNOWLEDGE_POINT_ID = "knowledgePointId"
    const val MAJOR_ID = "majorId"
    const val COURSE_ID = "courseId"
    const val BOOK_ID = "bookId"
    const val CHAPTER_ID = "chapterId"
    const val QUERY = "q"
    const val TYPE = "type"
    const val PAGE = "page"
}
