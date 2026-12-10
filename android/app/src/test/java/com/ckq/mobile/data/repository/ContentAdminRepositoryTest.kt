package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.StatusUpdateRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import kotlin.test.assertFailsWith
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any

/**
 * 内容管理 Repository 单元测试（AND-T-046）
 * 验证知识点/著作录入、上下架、审计日志、字段校验（FR-06.1~06.4, MFR-06.5）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ContentAdminRepositoryTest {

    private val apiClient: ApiClient = mock<ApiClient>()
    private val errorHandler: ErrorHandler = mock<ErrorHandler>()
    private val repository = ContentAdminRepository(apiClient, errorHandler)

    @Test
    fun createKnowledgePoint_returnsIdResponse() = runTest {
        val dto = com.ckq.mobile.model.KnowledgePointCreateDTO("标题", "d1", null, null, "正文", emptyList(), emptyList(), "上架")
        whenever(apiClient.api.createKnowledgePoint(dto)).thenReturn(com.ckq.mobile.model.IdResponse("kp001"))

        val result = repository.createKnowledgePoint(dto)
        assertEquals("kp001", result.标识)
    }

    @Test
    fun createKnowledgePoint_failure_throwsMappedError() = runTest {
        val dto = com.ckq.mobile.model.KnowledgePointCreateDTO("标题", "d1", null, null, "正文", emptyList(), emptyList(), "上架")
        val error = ErrorHandler.AppException.ValidationException("字段校验错误")
        whenever(apiClient.api.createKnowledgePoint(dto)).thenThrow(RuntimeError("校验失败"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.ValidationException> {
            repository.createKnowledgePoint(dto)
        }
    }

    @Test
    fun updateKnowledgePoint_returnsSuccess() = runTest {
        val dto = com.ckq.mobile.model.KnowledgePointUpdateDTO("更新", "d1", null, null, "正文", emptyList(), emptyList(), "上架")
        whenever(apiClient.api.updateKnowledgePoint("kp001", dto)).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        val result = repository.updateKnowledgePoint("kp001", dto)
        assertTrue(result.success)
    }

    @Test
    fun updateKnowledgePointStatus_sendsStatusRequest() = runTest {
        whenever(apiClient.api.updateKnowledgePointStatus("kp001", StatusUpdateRequest("下架"))).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        val result = repository.updateKnowledgePointStatus("kp001", "下架")
        assertTrue(result.success)
    }

    @Test
    fun createBook_returnsIdResponse() = runTest {
        val dto = com.ckq.mobile.model.BookCreateDTO("书名", "作者", "简介", "d1", null, "上架")
        whenever(apiClient.api.createBook(dto)).thenReturn(com.ckq.mobile.model.IdResponse("b001"))

        val result = repository.createBook(dto)
        assertEquals("b001", result.标识)
    }

    @Test
    fun createBookChapter_returnsSuccess() = runTest {
        val dto = com.ckq.mobile.model.BookChapterCreateDTO("第一章", 1, null, "正文", 1)
        whenever(apiClient.api.createBookChapter("b001", dto)).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        val result = repository.createBookChapter("b001", dto)
        assertTrue(result.success)
    }

    @Test
    fun updateBookStatus_sendsStatusRequest() = runTest {
        whenever(apiClient.api.updateBookStatus("b001", StatusUpdateRequest("下架"))).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        val result = repository.updateBookStatus("b001", "下架")
        assertTrue(result.success)
    }

    @Test
    fun getAuditLogs_returnsList() = runTest {
        val logs = listOf(com.ckq.mobile.model.AuditLog("log1", "u1", "admin", "CREATE", "创建知识点", "127.0.0.1", "2026-01-01"))
        whenever(apiClient.api.getAuditLogs()).thenReturn(logs)

        val result = repository.getAuditLogs()
        assertEquals(1, result.size)
        assertEquals("admin", result[0].操作人)
    }

    @Test
    fun getAuditLogs_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.AuthorizationException("无权限访问")
        whenever(apiClient.api.getAuditLogs()).thenThrow(RuntimeError("无权限"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.AuthorizationException> {
            repository.getAuditLogs()
        }
    }
}