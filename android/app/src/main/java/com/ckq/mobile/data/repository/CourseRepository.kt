package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.CourseChapterNode
import com.ckq.mobile.model.CourseDTO
import com.ckq.mobile.model.CourseSearchResultDTO
import com.ckq.mobile.model.MajorDTO
import com.ckq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 课程浏览 Repository（AND-T-032）
 * 封装 API 调用（GET /api/v1/majors、GET /majors/{id}/courses、GET /courses/{id}、GET /courses/{id}/search），
 * 含离线缓存。
 * 满足 FR-02.1~FR-02.6、MFR-02.3 离线缓存。
 */
@Singleton
class CourseRepository @Inject constructor(
    private val apiClient: ApiClient,
    private val offlineCacheRepository: OfflineCacheRepository,
    private val errorHandler: ErrorHandler
) {

    /**
     * 获取专业列表（API-05）。
     */
    suspend fun getMajors(): List<MajorDTO> {
        return try {
            apiClient.api.getMajors().list
        } catch (e: Exception) {
            Logger.error("CourseRepository", "getMajors failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取专业课程列表（API-06）。
     */
    suspend fun getCourses(majorId: String): List<CourseDTO> {
        return try {
            apiClient.api.getCourses(majorId).list
        } catch (e: Exception) {
            Logger.error("CourseRepository", "getCourses failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取课程章节树（API-07），含离线缓存（MFR-02.3）。
     */
    suspend fun getCourseChapters(courseId: String): List<CourseChapterNode> {
        val cached = offlineCacheRepository.getCourseChapterByCourseId(courseId)
        if (cached != null) {
            return cached.toChapterNodes()
        }
        return try {
            val nodes = apiClient.api.getCourseChapters(courseId)
            offlineCacheRepository.saveCourseChapterCache(nodes.toCache(courseId))
            nodes
        } catch (e: Exception) {
            Logger.error("CourseRepository", "getCourseChapters failed: ${e.message}")
            if (cached != null) return cached.toChapterNodes()
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 课程内检索（API-08）。
     */
    suspend fun searchCourse(courseId: String, keyword: String): List<CourseSearchResultDTO> {
        return try {
            apiClient.api.searchCourse(courseId, keyword).list
        } catch (e: Exception) {
            Logger.error("CourseRepository", "searchCourse failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }
}

private fun List<CourseChapterNode>.toCache(courseId: String): com.ckq.mobile.model.CourseChapterCache {
    val gson = com.google.gson.Gson()
    val first = this.firstOrNull()
    return com.ckq.mobile.model.CourseChapterCache(
        章节标识 = courseId,
        课程标识 = courseId,
        章节标题 = "课程章节树",
        层级 = 0,
        章节内容 = "",
        子章节 = gson.toJson(this),
        缓存时间 = System.currentTimeMillis()
    )
}

private fun com.ckq.mobile.model.CourseChapterCache.toChapterNodes(): List<CourseChapterNode> {
    val gson = com.google.gson.Gson()
    val type = object : com.google.gson.reflect.TypeToken<List<CourseChapterNode>>() {}.type
    return gson.fromJson(this.子章节, type)
}
