package com.ckq.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ckq.mobile.data.repository.CourseRepository
import com.ckq.mobile.model.CourseChapterNode
import com.ckq.mobile.model.CourseDTO
import com.ckq.mobile.model.CourseSearchResultDTO
import com.ckq.mobile.model.MajorDTO
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 课程浏览 ViewModel（AND-T-032）
 * 实现课程状态管理，StateFlow 响应式。
 * 满足 FR-02.1~FR-02.6、MFR-02.1~02.4。
 */
@HiltViewModel
class CourseViewModel @Inject constructor(
    private val courseRepository: CourseRepository
) : ViewModel() {

    val majorList: StateFlow<List<MajorDTO>> = MutableStateFlow(emptyList())
    val courseList: StateFlow<List<CourseDTO>> = MutableStateFlow(emptyList())
    val chapterTree: StateFlow<List<CourseChapterNode>> = MutableStateFlow(emptyList())
    val expandedChapters: StateFlow<Set<String>> = MutableStateFlow(emptySet())
    val searchResults: StateFlow<List<CourseSearchResultDTO>> = MutableStateFlow(emptyList())
    val isLoading: StateFlow<Boolean> = MutableStateFlow(false)
    val error: StateFlow<String?> = MutableStateFlow(null)

    private val _majorList get() = majorList as MutableStateFlow
    private val _courseList get() = courseList as MutableStateFlow
    private val _chapterTree get() = chapterTree as MutableStateFlow
    private val _expandedChapters get() = expandedChapters as MutableStateFlow
    private val _searchResults get() = searchResults as MutableStateFlow
    private val _isLoading get() = isLoading as MutableStateFlow
    private val _error get() = error as MutableStateFlow

    fun loadMajors() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _majorList.value = courseRepository.getMajors()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadCourses(majorId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _courseList.value = courseRepository.getCourses(majorId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadCourseChapters(courseId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _chapterTree.value = courseRepository.getCourseChapters(courseId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchCourse(courseId: String, keyword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _searchResults.value = courseRepository.searchCourse(courseId, keyword)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleChapter(chapterId: String) {
        val current = _expandedChapters.value
        _expandedChapters.value = if (current.contains(chapterId)) current - chapterId else current + chapterId
    }
}
