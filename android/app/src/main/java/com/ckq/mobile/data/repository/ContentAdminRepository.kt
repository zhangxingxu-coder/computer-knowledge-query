package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.AuditLog
import com.ckq.mobile.model.BookChapterCreateDTO
import com.ckq.mobile.model.BookCreateDTO
import com.ckq.mobile.model.IdResponse
import com.ckq.mobile.model.KnowledgePointCreateDTO
import com.ckq.mobile.model.KnowledgePointUpdateDTO
import com.ckq.mobile.model.StatusUpdateRequest
import com.ckq.mobile.model.SuccessResponse
import com.ckq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 内容管理 Repository（AND-T-041）
 * 封装 API 调用（POST/PUT/PATCH /api/v1/admin/knowledge-points、/books、/audit-logs）。
 * 满足 FR-06.1~FR-06.4、MFR-06.5。
 */
@Singleton
class ContentAdminRepository @Inject constructor(
    private val apiClient: ApiClient,
    private val errorHandler: ErrorHandler
) {

    /**
     * 知识点录入（API-20）。
     */
    suspend fun createKnowledgePoint(dto: KnowledgePointCreateDTO): IdResponse {
        return try {
            apiClient.api.createKnowledgePoint(dto)
        } catch (e: Exception) {
            Logger.error("ContentAdminRepo", "createKnowledgePoint failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 知识点编辑（API-21）。
     */
    suspend fun updateKnowledgePoint(knowledgePointId: String, dto: KnowledgePointUpdateDTO): SuccessResponse {
        return try {
            apiClient.api.updateKnowledgePoint(knowledgePointId, dto)
        } catch (e: Exception) {
            Logger.error("ContentAdminRepo", "updateKnowledgePoint failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 知识点上下架（API-22，MFR-06.5）。
     */
    suspend fun updateKnowledgePointStatus(knowledgePointId: String, status: String): SuccessResponse {
        return try {
            apiClient.api.updateKnowledgePointStatus(knowledgePointId, StatusUpdateRequest(status))
        } catch (e: Exception) {
            Logger.error("ContentAdminRepo", "updateKPStatus failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 著作录入（API-23）。
     */
    suspend fun createBook(dto: BookCreateDTO): IdResponse {
        return try {
            apiClient.api.createBook(dto)
        } catch (e: Exception) {
            Logger.error("ContentAdminRepo", "createBook failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 章节录入（API-24）。
     */
    suspend fun createBookChapter(bookId: String, dto: BookChapterCreateDTO): SuccessResponse {
        return try {
            apiClient.api.createBookChapter(bookId, dto)
        } catch (e: Exception) {
            Logger.error("ContentAdminRepo", "createBookChapter failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 著作上下架（API-25，MFR-06.5）。
     */
    suspend fun updateBookStatus(bookId: String, status: String): SuccessResponse {
        return try {
            apiClient.api.updateBookStatus(bookId, StatusUpdateRequest(status))
        } catch (e: Exception) {
            Logger.error("ContentAdminRepo", "updateBookStatus failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 审计日志查询（API-26，NFR-03.4）。
     */
    suspend fun getAuditLogs(): List<AuditLog> {
        return try {
            apiClient.api.getAuditLogs()
        } catch (e: Exception) {
            Logger.error("ContentAdminRepo", "getAuditLogs failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }
}
