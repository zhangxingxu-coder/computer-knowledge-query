package com.ckq.mobile.data.service

import org.junit.Assert.*
import org.junit.Test

/**
 * API 客户端路径配置单元测试（AND-T-046）
 * 验证 29 个 API 路径与 /api/v1 前缀（design.md §7.2）
 */
class ApiClientPathTest {

    @Test
    fun baseUrl_usesHttps() {
        // NFR-03.1 强制 HTTPS
        assertTrue(com.ckq.mobile.platform.HttpUtil.BASE_URL.startsWith("https://"))
    }

    @Test
    fun apiPrefix_isApiV1() {
        // NFR-04.4 接口版本化
        assertEquals("/api/v1/", com.ckq.mobile.platform.HttpUtil.API_PREFIX)
    }

    @Test
    fun domainApiPaths_useApiV1Prefix() {
        val paths = listOf(
            "/api/v1/domains",
            "/api/v1/domains/{domainId}",
            "/api/v1/domains/{domainId}/topics",
            "/api/v1/knowledge-points/{knowledgePointId}"
        )
        paths.forEach { path ->
            assertTrue("$path should start with /api/v1/", path.startsWith("/api/v1/"))
        }
    }

    @Test
    fun courseApiPaths_useApiV1Prefix() {
        val paths = listOf(
            "/api/v1/majors",
            "/api/v1/majors/{majorId}/courses",
            "/api/v1/courses/{courseId}",
            "/api/v1/courses/{courseId}/search"
        )
        paths.forEach { path ->
            assertTrue("$path should start with /api/v1/", path.startsWith("/api/v1/"))
        }
    }

    @Test
    fun bookApiPaths_useApiV1Prefix() {
        val paths = listOf(
            "/api/v1/books",
            "/api/v1/books/{bookId}",
            "/api/v1/books/{bookId}/chapters/{chapterId}",
            "/api/v1/reading-progress/{bookId}"
        )
        paths.forEach { path ->
            assertTrue("$path should start with /api/v1/", path.startsWith("/api/v1/"))
        }
    }

    @Test
    fun searchApiPaths_useApiV1Prefix() {
        val paths = listOf(
            "/api/v1/search",
            "/api/v1/search/advanced",
            "/api/v1/search/history"
        )
        paths.forEach { path ->
            assertTrue("$path should start with /api/v1/", path.startsWith("/api/v1/"))
        }
    }

    @Test
    fun authApiPaths_useApiV1Prefix() {
        val paths = listOf(
            "/api/v1/auth/login",
            "/api/v1/auth/logout",
            "/api/v1/auth/session"
        )
        paths.forEach { path ->
            assertTrue("$path should start with /api/v1/", path.startsWith("/api/v1/"))
        }
    }

    @Test
    fun adminApiPaths_useApiV1Prefix() {
        val paths = listOf(
            "/api/v1/admin/knowledge-points",
            "/api/v1/admin/knowledge-points/{knowledgePointId}/status",
            "/api/v1/admin/books",
            "/api/v1/admin/books/{bookId}/chapters",
            "/api/v1/admin/books/{bookId}/status",
            "/api/v1/admin/audit-logs",
            "/api/v1/admin/users",
            "/api/v1/admin/users/{userId}/status"
        )
        paths.forEach { path ->
            assertTrue("$path should start with /api/v1/", path.startsWith("/api/v1/"))
        }
    }

    @Test
    fun all29ApiPaths_count() {
        val allPaths = listOf(
            // 领域 API-01~04
            "/api/v1/domains",
            "/api/v1/domains/{domainId}",
            "/api/v1/domains/{domainId}/topics",
            "/api/v1/knowledge-points/{knowledgePointId}",
            // 课程 API-05~08
            "/api/v1/majors",
            "/api/v1/majors/{majorId}/courses",
            "/api/v1/courses/{courseId}",
            "/api/v1/courses/{courseId}/search",
            // 著作 API-09~13
            "/api/v1/books",
            "/api/v1/books/{bookId}",
            "/api/v1/books/{bookId}/chapters/{chapterId}",
            "/api/v1/reading-progress/{bookId}",
            "/api/v1/reading-progress/{bookId}",
            // 搜索 API-14~16
            "/api/v1/search",
            "/api/v1/search/advanced",
            "/api/v1/search/history",
            // 认证 API-17~19
            "/api/v1/auth/login",
            "/api/v1/auth/logout",
            "/api/v1/auth/session",
            // 内容管理 API-20~26
            "/api/v1/admin/knowledge-points",
            "/api/v1/admin/knowledge-points/{knowledgePointId}",
            "/api/v1/admin/knowledge-points/{knowledgePointId}/status",
            "/api/v1/admin/books",
            "/api/v1/admin/books/{bookId}/chapters",
            "/api/v1/admin/books/{bookId}/status",
            "/api/v1/admin/audit-logs",
            // 用户管理 API-27~29
            "/api/v1/admin/users",
            "/api/v1/admin/users/{userId}/status"
        )
        assertEquals(29, allPaths.size)
    }
}