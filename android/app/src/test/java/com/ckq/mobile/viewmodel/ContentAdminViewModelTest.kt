package com.ckq.mobile.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.ckq.mobile.data.repository.ContentAdminRepository
import com.ckq.mobile.model.AuditLog
import com.ckq.mobile.model.BookCreateDTO
import com.ckq.mobile.model.KnowledgePointCreateDTO
import com.ckq.mobile.model.KnowledgePointUpdateDTO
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
import org.mockito.kotlin.verify

/**
 * 内容管理 ViewModel 单元测试（AND-T-046）
 * 验证知识点录入/编辑/上下架、著作录入、字段校验（FR-06.1~06.4, MFR-06.1~06.5）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ContentAdminViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var contentAdminRepository: ContentAdminRepository
    private lateinit var viewModel: ContentAdminViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        contentAdminRepository = mock<ContentAdminRepository>()
        viewModel = ContentAdminViewModel(contentAdminRepository)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialize_defaultState() {
        assertTrue(viewModel.auditLogs.value.isEmpty())
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
        assertTrue(viewModel.validationErrors.value.isEmpty())
        assertNull(viewModel.lastCreatedId.value)
    }

    @Test
    fun createKnowledgePoint_success_setsLastCreatedId() = kotlinx.coroutines.test.runTest {
        val dto = KnowledgePointCreateDTO("进程同步", "d1", null, null, "正文", listOf("进程"), emptyList(), "上架")
        whenever(contentAdminRepository.createKnowledgePoint(dto)).thenReturn(com.ckq.mobile.model.IdResponse("kp001"))

        viewModel.createKnowledgePoint(dto)
        advanceUntilIdle()

        assertEquals("kp001", viewModel.lastCreatedId.value)
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun createKnowledgePoint_failure_setsError() = kotlinx.coroutines.test.runTest {
        val dto = KnowledgePointCreateDTO("进程同步", "d1", null, null, "正文", listOf("进程"), emptyList(), "上架")
        whenever(contentAdminRepository.createKnowledgePoint(dto)).thenThrow(RuntimeError("保存失败"))

        viewModel.createKnowledgePoint(dto)
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("保存失败") == true)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun updateKnowledgePoint_success() = kotlinx.coroutines.test.runTest {
        val dto = KnowledgePointCreateDTO("更新标题", "d1", null, null, "更新正文", emptyList(), emptyList(), "上架")
        whenever(contentAdminRepository.updateKnowledgePoint("kp001", KnowledgePointUpdateDTO("更新标题", "d1", null, null, "更新正文", emptyList(), emptyList(), "上架"))).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        viewModel.updateKnowledgePoint("kp001", dto)
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun updateKnowledgePoint_failure_setsError() = kotlinx.coroutines.test.runTest {
        val dto = KnowledgePointCreateDTO("更新标题", "d1", null, null, "更新正文", emptyList(), emptyList(), "上架")
        whenever(contentAdminRepository.updateKnowledgePoint("kp001", KnowledgePointUpdateDTO("更新标题", "d1", null, null, "更新正文", emptyList(), emptyList(), "上架"))).thenThrow(RuntimeError("更新失败"))

        viewModel.updateKnowledgePoint("kp001", dto)
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("更新失败") == true)
    }

    @Test
    fun updateKnowledgePointStatus_success() = kotlinx.coroutines.test.runTest {
        whenever(contentAdminRepository.updateKnowledgePointStatus("kp001", "下架")).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        viewModel.updateKnowledgePointStatus("kp001", "下架")
        advanceUntilIdle()

        assertNull(viewModel.error.value)
    }

    @Test
    fun updateKnowledgePointStatus_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(contentAdminRepository.updateKnowledgePointStatus("kp001", "下架")).thenThrow(RuntimeError("无权限"))

        viewModel.updateKnowledgePointStatus("kp001", "下架")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("无权限") == true)
    }

    @Test
    fun createBook_success_setsLastCreatedId() = kotlinx.coroutines.test.runTest {
        val dto = BookCreateDTO("书名", "作者", "简介", "d1", null, "上架")
        whenever(contentAdminRepository.createBook(dto)).thenReturn(com.ckq.mobile.model.IdResponse("b001"))

        viewModel.createBook(dto)
        advanceUntilIdle()

        assertEquals("b001", viewModel.lastCreatedId.value)
    }

    @Test
    fun createBook_failure_setsError() = kotlinx.coroutines.test.runTest {
        val dto = BookCreateDTO("书名", "作者", "简介", "d1", null, "上架")
        whenever(contentAdminRepository.createBook(dto)).thenThrow(RuntimeError("保存失败"))

        viewModel.createBook(dto)
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("保存失败") == true)
    }

    @Test
    fun createBookChapter_success() = kotlinx.coroutines.test.runTest {
        val dto = com.ckq.mobile.model.BookChapterCreateDTO("第一章", 1, null, "正文", 1)
        whenever(contentAdminRepository.createBookChapter("b001", dto)).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        viewModel.createBookChapter("b001", dto)
        advanceUntilIdle()

        assertNull(viewModel.error.value)
    }

    @Test
    fun createBookChapter_failure_setsError() = kotlinx.coroutines.test.runTest {
        val dto = com.ckq.mobile.model.BookChapterCreateDTO("第一章", 1, null, "正文", 1)
        whenever(contentAdminRepository.createBookChapter("b001", dto)).thenThrow(RuntimeError("章节录入失败"))

        viewModel.createBookChapter("b001", dto)
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("章节录入失败") == true)
    }

    @Test
    fun updateBookStatus_success() = kotlinx.coroutines.test.runTest {
        whenever(contentAdminRepository.updateBookStatus("b001", "下架")).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        viewModel.updateBookStatus("b001", "下架")
        advanceUntilIdle()

        assertNull(viewModel.error.value)
    }

    @Test
    fun updateBookStatus_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(contentAdminRepository.updateBookStatus("b001", "下架")).thenThrow(RuntimeError("无权限"))

        viewModel.updateBookStatus("b001", "下架")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("无权限") == true)
    }

    @Test
    fun loadAuditLogs_success_updatesAuditLogs() = kotlinx.coroutines.test.runTest {
        val logs = listOf(
            AuditLog("log1", "u1", "admin", "CREATE", "创建知识点", "127.0.0.1", "2026-01-01")
        )
        whenever(contentAdminRepository.getAuditLogs()).thenReturn(logs)

        viewModel.loadAuditLogs()
        advanceUntilIdle()

        assertEquals(1, viewModel.auditLogs.value.size)
        assertEquals("admin", viewModel.auditLogs.value[0].操作人)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadAuditLogs_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(contentAdminRepository.getAuditLogs()).thenThrow(RuntimeError("无权限"))

        viewModel.loadAuditLogs()
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("无权限") == true)
    }

    @Test
    fun validateKnowledgePoint_emptyTitle_returnsFalse() {
        val dto = KnowledgePointCreateDTO("", "d1", null, null, "正文", emptyList(), emptyList(), "上架")
        val result = viewModel.validateKnowledgePoint(dto)
        assertFalse(result)
        assertTrue(viewModel.validationErrors.value.containsKey("title"))
    }

    @Test
    fun validateKnowledgePoint_emptyDomainId_returnsFalse() {
        val dto = KnowledgePointCreateDTO("标题", "", null, null, "正文", emptyList(), emptyList(), "上架")
        val result = viewModel.validateKnowledgePoint(dto)
        assertFalse(result)
        assertTrue(viewModel.validationErrors.value.containsKey("domainId"))
    }

    @Test
    fun validateKnowledgePoint_emptyContent_returnsFalse() {
        val dto = KnowledgePointCreateDTO("标题", "d1", null, null, "", emptyList(), emptyList(), "上架")
        val result = viewModel.validateKnowledgePoint(dto)
        assertFalse(result)
        assertTrue(viewModel.validationErrors.value.containsKey("content"))
    }

    @Test
    fun validateKnowledgePoint_allFieldsPresent_returnsTrue() {
        val dto = KnowledgePointCreateDTO("标题", "d1", null, null, "正文", emptyList(), emptyList(), "上架")
        val result = viewModel.validateKnowledgePoint(dto)
        assertTrue(result)
        assertTrue(viewModel.validationErrors.value.isEmpty())
    }
}