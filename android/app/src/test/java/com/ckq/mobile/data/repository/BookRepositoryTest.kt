package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.ChapterContentDTO
import com.ckq.mobile.model.ReadingProgressDTO
import com.ckq.mobile.model.BreadcrumbItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import kotlin.test.assertFailsWith
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any
import org.mockito.kotlin.verify

/**
 * 著作阅读 Repository 单元测试（AND-T-046）
 * 验证著作列表、章节内容、阅读进度同步、离线缓存（FR-03.1~03.8, MFR-03.2/03.6）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BookRepositoryTest {

    private val apiClient: ApiClient = mock<ApiClient>()
    private val offlineCacheRepository: OfflineCacheRepository = mock<OfflineCacheRepository>()
    private val errorHandler: ErrorHandler = mock<ErrorHandler>()
    private val repository = BookRepository(apiClient, offlineCacheRepository, errorHandler)

    @Test
    fun getBooks_returnsList() = runTest {
        val books = listOf(com.ckq.mobile.model.BookDTO("b1", "书名", "作者", "简介", "d1", "操作系统", null, "上架", "2026-01-01"))
        whenever(apiClient.api.getBooks(domainId = null)).thenReturn(com.ckq.mobile.data.service.PageResult(1, books))

        val result = repository.getBooks()
        assertEquals(1, result.size)
        assertEquals("书名", result[0].书名)
    }

    @Test
    fun getBooks_withDomainId_filters() = runTest {
        val books = listOf(com.ckq.mobile.model.BookDTO("b1", "书名", "作者", "简介", "d1", "操作系统", null, "上架", "2026-01-01"))
        whenever(apiClient.api.getBooks(domainId = "d1")).thenReturn(com.ckq.mobile.data.service.PageResult(1, books))

        val result = repository.getBooks("d1")
        assertEquals(1, result.size)
    }

    @Test
    fun getBookDetail_returnsDetail() = runTest {
        val detail = com.ckq.mobile.model.BookDetailDTO("b1", "书名", "作者", "简介", "d1", "操作系统", null, "上架", emptyList())
        whenever(apiClient.api.getBookDetail("b1")).thenReturn(detail)

        val result = repository.getBookDetail("b1")
        assertEquals("b1", result.著作标识)
    }

    @Test
    fun getBookDetail_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.ResourceNotFoundException("著作不存在")
        whenever(apiClient.api.getBookDetail("b1")).thenThrow(RuntimeError("著作不存在"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.ResourceNotFoundException> {
            repository.getBookDetail("b1")
        }
    }

    @Test
    fun getChapterContent_returnsContent() = runTest {
        val content = ChapterContentDTO("ch1", "b1", "第一章", "<p>正文</p>", emptyList(), emptyList())
        // 缓存未命中
        whenever(offlineCacheRepository.getChapterCache("ch1")).thenReturn(null)
        whenever(apiClient.api.getChapterContent("b1", "ch1", null)).thenReturn(content)

        val result = repository.getChapterContent("b1", "ch1")
        assertEquals("ch1", result.章节标识)
        assertEquals("b1", result.bookId)
        verify(offlineCacheRepository).saveChapterCache(any())
    }

    @Test
    fun getChapterContent_cacheHit_returnsCached() = runTest {
        val cache = com.ckq.mobile.model.ChapterCache(
            章节标识 = "ch1", 著作标识 = "b1", 章节标题 = "第一章",
            正文HTML = "<p>正文</p>", 高亮片段 = "[]", 面包屑 = "[]",
            缓存时间 = 1L, 缓存来源 = "online"
        )
        whenever(offlineCacheRepository.getChapterCache("ch1")).thenReturn(cache)

        val result = repository.getChapterContent("b1", "ch1")
        assertEquals("ch1", result.章节标识)
        assertEquals("b1", result.bookId)
    }

    @Test
    fun getReadingProgress_returnsProgress() = runTest {
        val progress = ReadingProgressDTO("r1", "u1", "b1", "ch5", "2026-01-01")
        whenever(apiClient.api.getReadingProgress("b1")).thenReturn(progress)

        val result = repository.getReadingProgress("b1")
        assertNotNull(result)
        assertEquals("ch5", result!!.最后章节标识)
    }

    @Test
    fun getReadingProgress_failure_returnsNull() = runTest {
        // 未登录或无进度时返回 null（不抛异常）
        whenever(apiClient.api.getReadingProgress("b1")).thenThrow(RuntimeError("未登录"))

        val result = repository.getReadingProgress("b1")
        assertNull(result)
    }

    @Test
    fun updateReadingProgress_success_returnsTrue() = runTest {
        whenever(apiClient.api.updateReadingProgress("b1", com.ckq.mobile.model.ReadingProgressUpdateRequest(lastChapterId = "ch5"))).thenReturn(com.ckq.mobile.model.ReadingProgressUpdateResponse("r1"))

        val result = repository.updateReadingProgress("b1", "ch5")
        assertTrue(result)
    }

    @Test
    fun updateReadingProgress_failure_returnsFalse() = runTest {
        whenever(apiClient.api.updateReadingProgress("b1", com.ckq.mobile.model.ReadingProgressUpdateRequest(lastChapterId = "ch5"))).thenThrow(RuntimeError("网络错误"))

        val result = repository.updateReadingProgress("b1", "ch5")
        assertFalse(result)
    }
}