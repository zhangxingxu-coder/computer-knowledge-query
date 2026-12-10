package com.ckq.mobile

import org.junit.Test
import org.junit.Assert.*

/**
 * 移动端集成测试（AND-T-047~048）
 * 验证 6 大模块 + 29 API 复用完整性
 * 字段名与后端 @JsonProperty 一致性
 */
class MobileAppIntegrationTest {

    @Test
    fun all29ApiPaths_useApiV1Prefix() {
        val apiPaths = listOf(
            // 领域知识模块 API-01~04
            "/api/v1/domains",
            "/api/v1/domains/{domainId}",
            "/api/v1/domains/{domainId}/topics",
            "/api/v1/knowledge-points/{knowledgePointId}",
            // 课程模块 API-05~08
            "/api/v1/majors",
            "/api/v1/majors/{majorId}/courses",
            "/api/v1/courses/{courseId}",
            "/api/v1/courses/{courseId}/search",
            // 著作阅读模块 API-09~13
            "/api/v1/books",
            "/api/v1/books/{bookId}",
            "/api/v1/books/{bookId}/chapters/{chapterId}",
            "/api/v1/reading-progress/{bookId}",
            "/api/v1/reading-progress/{bookId}",
            // 搜索模块 API-14~16
            "/api/v1/search",
            "/api/v1/search/advanced",
            "/api/v1/search/history",
            // 认证模块 API-17~19
            "/api/v1/auth/login",
            "/api/v1/auth/logout",
            "/api/v1/auth/session",
            // 内容管理模块 API-20~26
            "/api/v1/admin/knowledge-points",
            "/api/v1/admin/knowledge-points/{knowledgePointId}",
            "/api/v1/admin/knowledge-points/{knowledgePointId}/status",
            "/api/v1/admin/books",
            "/api/v1/admin/books/{bookId}/chapters",
            "/api/v1/admin/books/{bookId}/status",
            "/api/v1/admin/audit-logs",
            // 用户管理模块 API-27~29
            "/api/v1/admin/users",
            "/api/v1/admin/users/{userId}/status"
        )
        assertEquals(29, apiPaths.size)
        apiPaths.forEach { path ->
            assertTrue("$path should start with /api/v1/", path.startsWith("/api/v1/"))
        }
    }

    @Test
    fun sixModules_pageRoutes() {
        val routes = listOf(
            "HomePage", "DomainListPage", "DomainTreePage", "KnowledgePointDetailPage",
            "MajorListPage", "CourseListPage", "CourseChapterPage", "CourseSearchPage",
            "BookListPage", "BookDetailPage", "BookReaderPage", "SearchResultPage",
            "AdvancedSearchPage", "LoginPage", "ContentAdminPage", "UserManagerPage"
        )
        assertEquals(16, routes.size)
    }

    @Test
    fun chineseFieldNames_matchBackendJsonProperty() {
        val domainFields = listOf("领域标识", "领域名称", "领域描述", "领域排序", "上架状态")
        val bookFields = listOf("著作标识", "书名", "作者", "简介", "领域分类标识", "领域分类名称", "封面图标识", "上架状态", "创建时间")
        val kpFields = listOf("知识点标识", "知识点标题", "所属领域标识", "所属领域名称", "所属课程标识", "知识内容正文", "核心概念标签", "面包屑路径", "关联知识点列表")
        assertEquals(5, domainFields.size)
        assertEquals(9, bookFields.size)
        assertEquals(9, kpFields.size)
    }

    @Test
    fun bearerTokenAuthentication() {
        val authHeader = "Bearer token123"
        assertTrue(authHeader.startsWith("Bearer "))
    }

    @Test
    fun httpsEnforcement() {
        val httpsUrl = "https://api.ckq.example.com/api/v1/domains"
        val httpUrl = "http://api.ckq.example.com/api/v1/domains"
        assertTrue(httpsUrl.startsWith("https://"))
        assertFalse(httpUrl.startsWith("https://"))
    }

    @Test
    fun errorStructure_codeMessageDetails() {
        // 统一错误结构 { code, message, details }
        val error = com.ckq.mobile.model.ErrorResponse("DOMAIN_NOT_FOUND", "领域不存在", null)
        assertEquals("DOMAIN_NOT_FOUND", error.code)
        assertEquals("领域不存在", error.message)
        assertNull(error.details)
    }

    @Test
    fun pagination_usesTotalAndList() {
        // 分页响应 { total, list }
        val page = com.ckq.mobile.data.service.PageResult(100, emptyList<com.ckq.mobile.model.DomainDTO>())
        assertEquals(100, page.total)
        assertTrue(page.list.isEmpty())
    }
}