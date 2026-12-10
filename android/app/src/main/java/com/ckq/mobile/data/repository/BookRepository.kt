package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.BookDTO
import com.ckq.mobile.model.BookDetailDTO
import com.ckq.mobile.model.ChapterContentDTO
import com.ckq.mobile.model.ReadingProgressDTO
import com.ckq.mobile.model.ReadingProgressUpdateRequest
import com.ckq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 著作阅读 Repository（AND-T-035）
 * 封装 API 调用（GET /api/v1/books、GET /books/{id}、GET /books/{id}/chapters/{id}、
 * GET/PUT /reading-progress/{id}），含离线缓存。
 * 满足 FR-03.1~FR-03.8、MFR-03.2/03.6 离线缓存。
 */
@Singleton
class BookRepository @Inject constructor(
    private val apiClient: ApiClient,
    private val offlineCacheRepository: OfflineCacheRepository,
    private val errorHandler: ErrorHandler
) {

    /**
     * 获取著作列表（API-09）。
     */
    suspend fun getBooks(domainId: String? = null): List<BookDTO> {
        return try {
            apiClient.api.getBooks(domainId = domainId).list
        } catch (e: Exception) {
            Logger.error("BookRepository", "getBooks failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取著作详情（API-10）。
     */
    suspend fun getBookDetail(bookId: String): BookDetailDTO {
        return try {
            apiClient.api.getBookDetail(bookId)
        } catch (e: Exception) {
            Logger.error("BookRepository", "getBookDetail failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取章节内容（API-11），含离线缓存（MFR-03.6）。
     * 离线优先：先查缓存，缓存未命中再请求网络并写入缓存。
     */
    suspend fun getChapterContent(
        bookId: String,
        chapterId: String,
        keyword: String? = null
    ): ChapterContentDTO {
        val cached = offlineCacheRepository.getChapterCache(chapterId)
        if (cached != null) {
            return cached.toChapterContentDTO()
        }
        return try {
            val content = apiClient.api.getChapterContent(bookId, chapterId, keyword)
            offlineCacheRepository.saveChapterCache(content.toCache())
            content
        } catch (e: Exception) {
            Logger.error("BookRepository", "getChapterContent failed: ${e.message}")
            if (cached != null) return cached.toChapterContentDTO()
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取阅读进度（API-12，需登录）。
     */
    suspend fun getReadingProgress(bookId: String): ReadingProgressDTO? {
        return try {
            apiClient.api.getReadingProgress(bookId)
        } catch (e: Exception) {
            Logger.error("BookRepository", "getReadingProgress failed: ${e.message}")
            null
        }
    }

    /**
     * 更新阅读进度（API-13，需登录，MFR-03.2 进度同步）。
     */
    suspend fun updateReadingProgress(bookId: String, chapterId: String): Boolean {
        return try {
            apiClient.api.updateReadingProgress(
                bookId,
                ReadingProgressUpdateRequest(lastChapterId = chapterId)
            )
            true
        } catch (e: Exception) {
            Logger.error("BookRepository", "updateReadingProgress failed: ${e.message}")
            false
        }
    }
}

private fun ChapterContentDTO.toCache(): com.ckq.mobile.model.ChapterCache {
    val gson = com.google.gson.Gson()
    return com.ckq.mobile.model.ChapterCache(
        章节标识 = this.章节标识,
        著作标识 = this.bookId,
        章节标题 = this.章节标题,
        正文HTML = this.正文HTML,
        高亮片段 = gson.toJson(this.高亮片段),
        面包屑 = gson.toJson(this.面包屑),
        缓存时间 = System.currentTimeMillis(),
        缓存来源 = "online"
    )
}

private fun com.ckq.mobile.model.ChapterCache.toChapterContentDTO(): ChapterContentDTO {
    val gson = com.google.gson.Gson()
    val type = object : com.google.gson.reflect.TypeToken<List<String>>() {}.type
    val breadcrumbType = object : com.google.gson.reflect.TypeToken<List<com.ckq.mobile.model.BreadcrumbItem>>() {}.type
    return ChapterContentDTO(
        章节标识 = this.章节标识,
        bookId = this.著作标识,
        章节标题 = this.章节标题,
        正文HTML = this.正文HTML,
        高亮片段 = gson.fromJson(this.高亮片段, type),
        面包屑 = gson.fromJson(this.面包屑, breadcrumbType)
    )
}
