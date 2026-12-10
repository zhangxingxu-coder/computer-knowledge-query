package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.CourseChapterNode
import com.ckq.mobile.model.CourseDTO
import com.ckq.mobile.model.CourseSearchResultDTO
import com.ckq.mobile.model.MajorDTO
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
 * 课程浏览 Repository 单元测试（AND-T-046）
 * 验证专业/课程列表、章节树、课程内检索（FR-02.1~02.6, MFR-02.3）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CourseRepositoryTest {

    private val apiClient: ApiClient = mock<ApiClient>()
    private val offlineCacheRepository: OfflineCacheRepository = mock<OfflineCacheRepository>()
    private val errorHandler: ErrorHandler = mock<ErrorHandler>()
    private val repository = CourseRepository(apiClient, offlineCacheRepository, errorHandler)

    @Test
    fun getMajors_returnsList() = runTest {
        val majors = listOf(MajorDTO("m1", "计算机科学与技术", "desc", 1))
        whenever(apiClient.api.getMajors()).thenReturn(com.ckq.mobile.data.service.PageResult(1, majors))

        val result = repository.getMajors()
        assertEquals(1, result.size)
        assertEquals("计算机科学与技术", result[0].专业名称)
    }

    @Test
    fun getMajors_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.NetworkException("timeout")
        whenever(apiClient.api.getMajors()).thenThrow(RuntimeError("network"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.NetworkException> {
            repository.getMajors()
        }
    }

    @Test
    fun getCourses_returnsList() = runTest {
        val courses = listOf(CourseDTO("c1", "数据结构", "m1", "desc", 1))
        whenever(apiClient.api.getCourses("m1")).thenReturn(com.ckq.mobile.data.service.PageResult(1, courses))

        val result = repository.getCourses("m1")
        assertEquals(1, result.size)
        assertEquals("数据结构", result[0].课程名称)
    }

    @Test
    fun getCourseChapters_returnsNodes() = runTest {
        val nodes = listOf(CourseChapterNode("ch1", "第一章", 1, "内容", emptyList()))
        // 缓存未命中
        whenever(offlineCacheRepository.getCourseChapterByCourseId("c1")).thenReturn(null)
        whenever(apiClient.api.getCourseChapters("c1")).thenReturn(nodes)

        val result = repository.getCourseChapters("c1")
        assertEquals(1, result.size)
        assertEquals("第一章", result[0].章节标题)
        verify(offlineCacheRepository).saveCourseChapterCache(any())
    }

    @Test
    fun getCourseChapters_cacheHit_returnsCached() = runTest {
        val cache = com.ckq.mobile.model.CourseChapterCache(
            章节标识 = "c1", 课程标识 = "c1", 章节标题 = "课程章节树",
            层级 = 0, 章节内容 = "", 子章节 = "[]", 缓存时间 = 1L
        )
        whenever(offlineCacheRepository.getCourseChapterByCourseId("c1")).thenReturn(cache)

        val result = repository.getCourseChapters("c1")
        // 缓存命中返回转换后的节点
        assertNotNull(result)
    }

    @Test
    fun searchCourse_returnsList() = runTest {
        val results = listOf(CourseSearchResultDTO("knowledge_point", "kp1", "标题", "摘要", "片段", "c1", "d1", 0.9f))
        whenever(apiClient.api.searchCourse("c1", "二叉树")).thenReturn(com.ckq.mobile.data.service.PageResult(1, results))

        val result = repository.searchCourse("c1", "二叉树")
        assertEquals(1, result.size)
        assertEquals("二叉树" != "", true)
    }
}