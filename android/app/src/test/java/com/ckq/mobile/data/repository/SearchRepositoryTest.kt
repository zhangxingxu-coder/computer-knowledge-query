package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.SearchHistoryDTO
import com.ckq.mobile.model.SearchResultItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import kotlin.test.assertFailsWith
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any

/**
 * 全文检索 Repository 单元测试（AND-T-046）
 * 验证搜索、高级检索、搜索历史去重（FR-04.1~04.8, MFR-04.4）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchRepositoryTest {

    private val apiClient: ApiClient = mock<ApiClient>()
    private val errorHandler: ErrorHandler = mock<ErrorHandler>()
    private val repository = SearchRepository(apiClient, errorHandler)

    @Test
    fun search_returnsResult() = runTest {
        val result = com.ckq.mobile.model.SearchResultDTO(
            total = 100,
            list = listOf(SearchResultItem("knowledge_point", "kp1", "进程同步", "摘要", "片段", "d1", 0.95f)),
            高亮关键词 = "进程",
            suggest = null
        )
        whenever(apiClient.api.search(q = "进程", type = null, page = 1, pageSize = 10)).thenReturn(result)

        val dto = repository.search("进程")
        assertEquals(100, dto.total)
        assertEquals(1, dto.list.size)
        assertEquals("进程", dto.高亮关键词)
    }

    @Test
    fun search_withType() = runTest {
        val result = com.ckq.mobile.model.SearchResultDTO(0, emptyList(), "", null)
        whenever(apiClient.api.search(q = "进程", type = "book_chapter", page = 1, pageSize = 10)).thenReturn(result)

        val dto = repository.search("进程", "book_chapter")
        assertEquals(0, dto.total)
    }

    @Test
    fun search_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.NetworkException("timeout")
        whenever(apiClient.api.search(q = "进程", type = null, page = 1, pageSize = 10)).thenThrow(RuntimeError("network"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.NetworkException> {
            repository.search("进程")
        }
    }

    @Test
    fun advancedSearch_returnsResult() = runTest {
        val result = com.ckq.mobile.model.SearchResultDTO(5, emptyList(), "", null)
        whenever(apiClient.api.advancedSearch(
            domainId = "d1", courseId = null, bookId = null, type = "knowledge_point", q = "进程", page = 1, pageSize = 10
        )).thenReturn(result)

        val dto = repository.advancedSearch(domainId = "d1", type = "knowledge_point", keyword = "进程")
        assertEquals(5, dto.total)
    }

    @Test
    fun advancedSearch_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.NetworkException("timeout")
        whenever(apiClient.api.advancedSearch(
            domainId = "d1", courseId = null, bookId = null, type = null, q = null, page = 1, pageSize = 10
        )).thenThrow(RuntimeError("network"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.NetworkException> {
            repository.advancedSearch(domainId = "d1")
        }
    }

    @Test
    fun getSearchHistory_returnsList() = runTest {
        val history = listOf(SearchHistoryDTO("h1", "u1", "进程", "2026-01-01"))
        whenever(apiClient.api.getSearchHistory()).thenReturn(com.ckq.mobile.model.SearchHistoryListDTO(history))

        val result = repository.getSearchHistory()
        assertEquals(1, result.size)
        assertEquals("进程", result[0].关键词)
    }

    @Test
    fun getSearchHistory_failure_returnsEmpty() = runTest {
        // 未登录返回空列表（不抛异常）
        whenever(apiClient.api.getSearchHistory()).thenThrow(RuntimeError("未登录"))

        val result = repository.getSearchHistory()
        assertTrue(result.isEmpty())
    }

    @Test
    fun deduplicateHistory_removesDuplicates() {
        val history = listOf(
            SearchHistoryDTO("h1", "u1", "进程", "t1"),
            SearchHistoryDTO("h2", "u1", "死锁", "t2"),
            SearchHistoryDTO("h3", "u1", "进程", "t3")
        )
        val result = repository.deduplicateHistory(history)
        assertEquals(2, result.size)
        assertEquals("进程", result[0].关键词)
        assertEquals("死锁", result[1].关键词)
    }

    @Test
    fun deduplicateHistory_truncatesTo10() {
        val history = mutableListOf<SearchHistoryDTO>()
        for (i in 1..15) {
            history.add(SearchHistoryDTO("h$i", "u1", "kw$i", "t$i"))
        }
        val result = repository.deduplicateHistory(history)
        assertEquals(10, result.size)
    }

    @Test
    fun deduplicateHistory_emptyInput_returnsEmpty() {
        val result = repository.deduplicateHistory(emptyList())
        assertTrue(result.isEmpty())
    }
}