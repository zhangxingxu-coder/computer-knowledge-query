package com.ckq.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ckq.mobile.data.repository.BookRepository
import com.ckq.mobile.model.BookDTO
import com.ckq.mobile.model.BookDetailDTO
import com.ckq.mobile.model.ChapterContentDTO
import com.ckq.mobile.model.ReadingProgressDTO
import com.ckq.mobile.ui.components.FontSizeLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 著作阅读 ViewModel（AND-T-035）
 * 实现著作阅读状态管理，StateFlow 响应式。
 * 满足 FR-03.1~FR-03.8、MFR-03.1~03.6。
 */
@HiltViewModel
class BookViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {

    val bookList: StateFlow<List<BookDTO>> = MutableStateFlow(emptyList())
    val bookDetail: StateFlow<BookDetailDTO?> = MutableStateFlow(null)
    val chapterContent: StateFlow<ChapterContentDTO?> = MutableStateFlow(null)
    val readingProgress: StateFlow<ReadingProgressDTO?> = MutableStateFlow(null)
    val fontSizeLevel: StateFlow<FontSizeLevel> = MutableStateFlow(FontSizeLevel.MEDIUM)
    val isLoading: StateFlow<Boolean> = MutableStateFlow(false)
    val error: StateFlow<String?> = MutableStateFlow(null)
    // 目录展开状态
    val expandedChapters: StateFlow<Set<String>> = MutableStateFlow(emptySet())

    private val _bookList get() = bookList as MutableStateFlow
    private val _bookDetail get() = bookDetail as MutableStateFlow
    private val _chapterContent get() = chapterContent as MutableStateFlow
    private val _readingProgress get() = readingProgress as MutableStateFlow
    private val _fontSizeLevel get() = fontSizeLevel as MutableStateFlow
    private val _isLoading get() = isLoading as MutableStateFlow
    private val _error get() = error as MutableStateFlow
    private val _expandedChapters get() = expandedChapters as MutableStateFlow

    fun loadBooks(domainId: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _bookList.value = bookRepository.getBooks(domainId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadBookDetail(bookId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _bookDetail.value = bookRepository.getBookDetail(bookId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadChapterContent(bookId: String, chapterId: String, keyword: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _chapterContent.value = bookRepository.getChapterContent(bookId, chapterId, keyword)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadReadingProgress(bookId: String) {
        viewModelScope.launch {
            try {
                _readingProgress.value = bookRepository.getReadingProgress(bookId)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updateReadingProgress(bookId: String, chapterId: String) {
        viewModelScope.launch {
            bookRepository.updateReadingProgress(bookId, chapterId)
        }
    }

    fun setFontSizeLevel(level: FontSizeLevel) {
        _fontSizeLevel.value = level
    }

    fun toggleChapter(chapterId: String) {
        val current = _expandedChapters.value
        _expandedChapters.value = if (current.contains(chapterId)) current - chapterId else current + chapterId
    }
}
