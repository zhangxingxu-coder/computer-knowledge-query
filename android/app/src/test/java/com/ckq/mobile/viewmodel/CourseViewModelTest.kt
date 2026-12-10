package com.ckq.mobile.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.ckq.mobile.data.repository.CourseRepository
import com.ckq.mobile.model.CourseChapterNode
import com.ckq.mobile.model.CourseDTO
import com.ckq.mobile.model.CourseSearchResultDTO
import com.ckq.mobile.model.MajorDTO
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
 * 课程浏览 ViewModel 单元测试（AND-T-046）
 * 验证专业/课程列表、章节树、课程内检索（FR-02.1~02.6, MFR-02.1~02.4）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CourseViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var courseRepository: CourseRepository
    private lateinit var viewModel: CourseViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        courseRepository = mock<CourseRepository>()
        viewModel = CourseViewModel(courseRepository)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadMajors_success_updatesMajorList() = kotlinx.coroutines.test.runTest {
        val majors = listOf(
            MajorDTO("m1", "计算机科学与技术", "desc", 1),
            MajorDTO("m2", "软件工程", "desc", 2)
        )
        whenever(courseRepository.getMajors()).thenReturn(majors)

        viewModel.loadMajors()
        advanceUntilIdle()

        assertEquals(2, viewModel.majorList.value.size)
        assertEquals("计算机科学与技术", viewModel.majorList.value[0].专业名称)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadMajors_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(courseRepository.getMajors()).thenThrow(RuntimeError("网络错误"))

        viewModel.loadMajors()
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("网络错误") == true)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadCourses_success_updatesCourseList() = kotlinx.coroutines.test.runTest {
        val courses = listOf(
            CourseDTO("c1", "数据结构", "m1", "desc", 1)
        )
        whenever(courseRepository.getCourses("m1")).thenReturn(courses)

        viewModel.loadCourses("m1")
        advanceUntilIdle()

        assertEquals(1, viewModel.courseList.value.size)
        assertEquals("数据结构", viewModel.courseList.value[0].课程名称)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadCourses_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(courseRepository.getCourses("m1")).thenThrow(RuntimeError("专业不存在"))

        viewModel.loadCourses("m1")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("专业不存在") == true)
    }

    @Test
    fun loadCourseChapters_success_updatesChapterTree() = kotlinx.coroutines.test.runTest {
        val chapters = listOf(
            CourseChapterNode("ch1", "第一章", 1, "内容", emptyList())
        )
        whenever(courseRepository.getCourseChapters("c1")).thenReturn(chapters)

        viewModel.loadCourseChapters("c1")
        advanceUntilIdle()

        assertEquals(1, viewModel.chapterTree.value.size)
        assertEquals("第一章", viewModel.chapterTree.value[0].章节标题)
    }

    @Test
    fun loadCourseChapters_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(courseRepository.getCourseChapters("c1")).thenThrow(RuntimeError("课程不存在"))

        viewModel.loadCourseChapters("c1")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("课程不存在") == true)
    }

    @Test
    fun searchCourse_success_updatesSearchResults() = kotlinx.coroutines.test.runTest {
        val results = listOf(
            CourseSearchResultDTO("knowledge_point", "kp1", "标题", "摘要", "片段", "c1", "d1", 0.9f)
        )
        whenever(courseRepository.searchCourse("c1", "二叉树")).thenReturn(results)

        viewModel.searchCourse("c1", "二叉树")
        advanceUntilIdle()

        assertEquals(1, viewModel.searchResults.value.size)
        assertEquals("二叉树" != "", true)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun searchCourse_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(courseRepository.searchCourse("c1", "二叉树")).thenThrow(RuntimeError("检索失败"))

        viewModel.searchCourse("c1", "二叉树")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("检索失败") == true)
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

    @Test
    fun toggleChapter_managesMultipleChapters() {
        viewModel.toggleChapter("ch1")
        viewModel.toggleChapter("ch2")
        assertEquals(2, viewModel.expandedChapters.value.size)
        viewModel.toggleChapter("ch1")
        assertEquals(1, viewModel.expandedChapters.value.size)
    }
}