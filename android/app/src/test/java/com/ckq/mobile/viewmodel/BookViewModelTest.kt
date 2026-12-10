package com.ckq.mobile.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.ckq.mobile.data.repository.BookRepository
import com.ckq.mobile.model.BookDTO
import com.ckq.mobile.model.BookDetailDTO
import com.ckq.mobile.model.ChapterContentDTO
import com.ckq.mobile.model.ReadingProgressDTO
import com.ckq.mobile.model.BreadcrumbItem
import com.ckq.mobile.ui.components.FontSizeLevel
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
 * 著作阅读 ViewModel 单元测试（AND-T-046）
 * 验证著作列表、著作详情、章节内容、阅读进度、字号档位（FR-03.1~03.8, MFR-03.1~03.6）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BookViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var bookRepository: BookRepository
    private lateinit var viewModel: BookViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        bookRepository = mock<BookRepository>()
        viewModel = BookViewModel(bookRepository)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialize_defaultFontSizeIsMedium() {
        assertEquals(FontSizeLevel.MEDIUM, viewModel.fontSizeLevel.value)
    }

    @Test
    fun loadBooks_success_updatesBookList() = kotlinx.coroutines.test.runTest {
        val books = listOf(
            BookDTO("b1", "操作系统概念", "作者", "简介", "d1", "操作系统", null, "上架", "2026-01-01")
        )
        whenever(bookRepository.getBooks(null)).thenReturn(books)

        viewModel.loadBooks()
        advanceUntilIdle()

        assertEquals(1, viewModel.bookList.value.size)
        assertEquals("操作系统概念", viewModel.bookList.value[0].书名)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadBooks_withDomainId_filtersBooks() = kotlinx.coroutines.test.runTest {
        val books = listOf(BookDTO("b1", "书名", "作者", "简介", "d1", "操作系统", null, "上架", "2026-01-01"))
        whenever(bookRepository.getBooks("d1")).thenReturn(books)

        viewModel.loadBooks("d1")
        advanceUntilIdle()

        assertEquals(1, viewModel.bookList.value.size)
    }

    @Test
    fun loadBooks_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(bookRepository.getBooks(null)).thenThrow(RuntimeError("网络错误"))

        viewModel.loadBooks()
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("网络错误") == true)
    }

    @Test
    fun loadBookDetail_success_updatesDetail() = kotlinx.coroutines.test.runTest {
        val detail = BookDetailDTO("b1", "书名", "作者", "简介", "d1", "操作系统", null, "上架", emptyList())
        whenever(bookRepository.getBookDetail("b1")).thenReturn(detail)

        viewModel.loadBookDetail("b1")
        advanceUntilIdle()

        assertNotNull(viewModel.bookDetail.value)
        assertEquals("书名", viewModel.bookDetail.value!!.书名)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadBookDetail_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(bookRepository.getBookDetail("b1")).thenThrow(RuntimeError("著作不存在"))

        viewModel.loadBookDetail("b1")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("著作不存在") == true)
    }

    @Test
    fun loadChapterContent_success_updatesContent() = kotlinx.coroutines.test.runTest {
        val content = ChapterContentDTO("ch1", "b1", "第一章", "<p>正文</p>", emptyList(), emptyList())
        whenever(bookRepository.getChapterContent("b1", "ch1", null)).thenReturn(content)

        viewModel.loadChapterContent("b1", "ch1")
        advanceUntilIdle()

        assertNotNull(viewModel.chapterContent.value)
        assertEquals("第一章", viewModel.chapterContent.value!!.章节标题)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadChapterContent_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(bookRepository.getChapterContent("b1", "ch1", null)).thenThrow(RuntimeError("章节不存在"))

        viewModel.loadChapterContent("b1", "ch1")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("章节不存在") == true)
    }

    @Test
    fun loadReadingProgress_success_updatesProgress() = kotlinx.coroutines.test.runTest {
        val progress = ReadingProgressDTO("r1", "u1", "b1", "ch5", "2026-01-01")
        whenever(bookRepository.getReadingProgress("b1")).thenReturn(progress)

        viewModel.loadReadingProgress("b1")
        advanceUntilIdle()

        assertNotNull(viewModel.readingProgress.value)
        assertEquals("ch5", viewModel.readingProgress.value!!.最后章节标识)
    }

    @Test
    fun loadReadingProgress_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(bookRepository.getReadingProgress("b1")).thenThrow(RuntimeError("未登录"))

        viewModel.loadReadingProgress("b1")
        advanceUntilIdle()

        // loadReadingProgress 失败时设置 error
        assertTrue(viewModel.error.value?.contains("未登录") == true)
    }

    @Test
    fun updateReadingProgress_success_callsRepository() = kotlinx.coroutines.test.runTest {
        whenever(bookRepository.updateReadingProgress("b1", "ch5")).thenReturn(true)

        viewModel.updateReadingProgress("b1", "ch5")
        advanceUntilIdle()

        // 成功时不设置 error
        assertNull(viewModel.error.value)
    }

    @Test
    fun setFontSizeLevel_updatesFontSize() {
        viewModel.setFontSizeLevel(FontSizeLevel.LARGE)
        assertEquals(FontSizeLevel.LARGE, viewModel.fontSizeLevel.value)

        viewModel.setFontSizeLevel(FontSizeLevel.SMALL)
        assertEquals(FontSizeLevel.SMALL, viewModel.fontSizeLevel.value)
    }

    @Test
    fun toggleChapter_addsChapterToExpanded() {
        viewModel.toggleChapter("ch1")
        assertTrue(viewModel.expandedChapters.value.contains("ch1"))
    }

    @Test
    fun toggleChapter_removesChapterFromExpanded() {
        viewModel.toggleChapter("ch1")
        viewModel.toggleChapter("ch1")
        assertFalse(viewModel.expandedChapters.value.contains("ch1"))
    }
}