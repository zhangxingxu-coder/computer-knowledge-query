package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.SearchHistoryDTO
import com.ckq.mobile.model.SearchResultDTO
import com.ckq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 全文检索 Repository（AND-T-037）
 * 封装 API 调用（GET /api/v1/search、GET /search/advanced、GET /search/history），
 * 含搜索历史去重（≤10 条，FR-04.8）。
 * 满足 FR-04.1~FR-04.8、MFR-04.4 懒加载。
 */
@Singleton
class SearchRepository @Inject constructor(
    private val apiClient: ApiClient,
    private val errorHandler: ErrorHandler
) {

    /**
     * 全文搜索（API-14）。
     */
    suspend fun search(
        keyword: String,
        type: String? = null,
        page: Int = 1,
        pageSize: Int = 10
    ): SearchResultDTO {
        return try {
            apiClient.api.search(q = keyword, type = type, page = page, pageSize = pageSize)
        } catch (e: Exception) {
            Logger.error("SearchRepository", "search failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 高级检索（API-15）。
     */
    suspend fun advancedSearch(
        domainId: String? = null,
        courseId: String? = null,
        bookId: String? = null,
        type: String? = null,
        keyword: String? = null,
        page: Int = 1,
        pageSize: Int = 10
    ): SearchResultDTO {
        return try {
            apiClient.api.advancedSearch(
                domainId = domainId,
                courseId = courseId,
                bookId = bookId,
                type = type,
                q = keyword,
                page = page,
                pageSize = pageSize
            )
        } catch (e: Exception) {
            Logger.error("SearchRepository", "advancedSearch failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取搜索历史（API-16）。
     */
    suspend fun getSearchHistory(): List<SearchHistoryDTO> {
        return try {
            apiClient.api.getSearchHistory().list
        } catch (e: Exception) {
            Logger.error("SearchRepository", "getSearchHistory failed: ${e.message}")
            emptyList()
        }
    }

    /**
     * 搜索历史去重（≤10 条，FR-04.8）。
     * 按关键词去重，保留最近 10 条。
     */
    fun deduplicateHistory(history: List<SearchHistoryDTO>): List<SearchHistoryDTO> {
        val seen = linkedSetOf<String>()
        val result = mutableListOf<SearchHistoryDTO>()
        for (item in history) {
            if (seen.add(item.关键词)) {
                result.add(item)
            }
        }
        return result.take(10)
    }
}
