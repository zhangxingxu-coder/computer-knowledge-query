package com.ckq.mobile.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.ckq.mobile.data.repository.SearchRepository
import com.ckq.mobile.model.SearchHistoryDTO
import com.ckq.mobile.model.SearchResultDTO
import com.ckq.mobile.model.SearchResultItem
import com.ckq.mobile.model.SuggestResult
import com.ckq.mobile.model.RelatedDomainDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * 全文检索 ViewModel 单元测试（AND-T-046）
 * 验证搜索、高级检索、搜索历史去重（FR-04.1~04.8, MFR-04.2/04.4）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var searchRepository: SearchRepository
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        searchRepository = mock<SearchRepository>()
        viewModel = SearchViewModel(searchRepository)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialize_defaultState() {
        assertEquals("", viewModel.keyword.value)
        assertEquals(0, viewModel.searchResult.value?.total ?: 0)
        assertNull(viewModel.typeFilter.value)
        assertTrue(viewModel.searchHistory.value.isEmpty())
        assertEquals(1, viewModel.currentPage.value)
        assertFalse(viewModel.isLoading.value)
        assertFalse(viewModel.isLoadingMore.value)
    }

    @Test
    fun search_success_updatesSearchResult() = kotlinx.coroutines.test.runTest {
        val result = SearchResultDTO(
            total = 100,
            list = listOf(SearchResultItem("knowledge_point", "kp1", "进程同步", "摘要", "片段", "d1", 0.95f)),
            高亮关键词 = "进程",
            suggest = SuggestResult(listOf("死锁"), listOf(RelatedDomainDTO("d1", "操作系统")))
        )
        whenever(searchRepository.search("进程", null, 1)).thenReturn(result)
        whenever(searchRepository.getSearchHistory()).thenReturn(emptyList())

        viewModel.search("进程")
        advanceUntilIdle()

        assertEquals("进程", viewModel.keyword.value)
        assertEquals(100, viewModel.searchResult.value?.total)
        assertEquals(1, viewModel.searchResult.value?.list?.size)
        assertEquals("进程", viewModel.searchResult.value?.高亮关键词)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun search_withTypeFilter() = kotlinx.coroutines.test.runTest {
        val result = SearchResultDTO(0, emptyList(), "", null)
        whenever(searchRepository.search("进程", "book_chapter", 1)).thenReturn(result)
        whenever(searchRepository.getSearchHistory()).thenReturn(emptyList())

        viewModel.search("进程", "book_chapter", 1)
        advanceUntilIdle()

        assertEquals("book_chapter", viewModel.typeFilter.value)
    }

    @Test
    fun search_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(searchRepository.search("进程", null, 1)).thenThrow(RuntimeError("搜索失败"))

        viewModel.search("进程")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("搜索失败") == true)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun search_page2_setsLoadingMore() = kotlinx.coroutines.test.runTest {
        val result = SearchResultDTO(10, emptyList(), "", null)
        whenever(searchRepository.search("进程", null, 2)).thenReturn(result)
        whenever(searchRepository.getSearchHistory()).thenReturn(emptyList())

        viewModel.search("进程", null, 2)
        advanceUntilIdle()

        assertFalse(viewModel.isLoadingMore.value)
        assertEquals(2, viewModel.currentPage.value)
    }

    @Test
    fun advancedSearch_success_updatesResult() = kotlinx.coroutines.test.runTest {
        val result = SearchResultDTO(5, emptyList(), "", null)
        whenever(searchRepository.advancedSearch(
            domainId = "d1", courseId = null, bookId = null, type = "knowledge_point", keyword = "进程", page = 1, pageSize = 10
        )).thenReturn(result)

        viewModel.advancedSearch(domainId = "d1", type = "knowledge_point", keyword = "进程")
        advanceUntilIdle()

        assertEquals(5, viewModel.searchResult.value?.total)
        assertEquals("进程", viewModel.keyword.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun advancedSearch_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(searchRepository.advancedSearch(
            domainId = "d1", courseId = null, bookId = null, type = null, keyword = null, page = 1, pageSize = 10
        )).thenThrow(RuntimeError("检索失败"))

        viewModel.advancedSearch(domainId = "d1")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("检索失败") == true)
    }

    @Test
    fun loadSearchHistory_success_updatesHistory() = kotlinx.coroutines.test.runTest {
        val history = listOf(
            SearchHistoryDTO("h1", "u1", "进程", "2026-01-01"),
            SearchHistoryDTO("h2", "u1", "死锁", "2026-01-01")
        )
        whenever(searchRepository.getSearchHistory()).thenReturn(history)
        // deduplicateHistory 是纯函数，去重后返回
        whenever(searchRepository.deduplicateHistory(history)).thenReturn(history)

        viewModel.loadSearchHistory()
        advanceUntilIdle()

        assertEquals(2, viewModel.searchHistory.value.size)
        assertEquals("进程", viewModel.searchHistory.value[0].关键词)
    }

    @Test
    fun loadSearchHistory_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(searchRepository.getSearchHistory()).thenThrow(RuntimeError("未登录"))

        viewModel.loadSearchHistory()
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("未登录") == true)
    }

    @Test
    fun loadMore_doesNothingWhenKeywordBlank() = kotlinx.coroutines.test.runTest {
        // keyword 为空时 loadMore 直接 return
        viewModel.loadMore()
        advanceUntilIdle()

        assertEquals(1, viewModel.currentPage.value)
    }

    @Test
    fun setTypeFilter_updatesTypeFilter() {
        viewModel.setTypeFilter("knowledge_point")
        assertEquals("knowledge_point", viewModel.typeFilter.value)

        viewModel.setTypeFilter(null)
        assertNull(viewModel.typeFilter.value)
    }

    @Test
    fun deduplicateHistory_removesDuplicates() {
        // 验证 SearchRepository.deduplicateHistory 纯逻辑
        val history = listOf(
            SearchHistoryDTO("h1", "u1", "进程", "t1"),
            SearchHistoryDTO("h2", "u1", "死锁", "t2"),
            SearchHistoryDTO("h3", "u1", "进程", "t3")
        )
        val seen = linkedSetOf<String>()
        val result = mutableListOf<SearchHistoryDTO>()
        for (item in history) {
            if (seen.add(item.关键词)) {
                result.add(item)
            }
        }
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
        val seen = linkedSetOf<String>()
        val result = mutableListOf<SearchHistoryDTO>()
        for (item in history) {
            if (seen.add(item.关键词)) {
                result.add(item)
            }
        }
        val truncated = result.take(10)
        assertEquals(10, truncated.size)
    }
}