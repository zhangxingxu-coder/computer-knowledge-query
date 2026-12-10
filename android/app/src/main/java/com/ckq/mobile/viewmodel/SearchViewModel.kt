package com.ckq.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ckq.mobile.data.repository.SearchRepository
import com.ckq.mobile.model.SearchResultDTO
import com.ckq.mobile.model.SearchResultItem
import com.ckq.mobile.model.SearchHistoryDTO
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 全文检索 ViewModel（AND-T-037）
 * 实现搜索状态管理，StateFlow 响应式。
 * 满足 FR-04.1~FR-04.8、MFR-04.2/04.4。
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    val keyword: StateFlow<String> = MutableStateFlow("")
    val searchResult: StateFlow<SearchResultDTO?> = MutableStateFlow(null)
    val typeFilter: StateFlow<String?> = MutableStateFlow(null)
    val searchHistory: StateFlow<List<SearchHistoryDTO>> = MutableStateFlow(emptyList())
    val currentPage: StateFlow<Int> = MutableStateFlow(1)
    val isLoadingMore: StateFlow<Boolean> = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = MutableStateFlow(false)
    val error: StateFlow<String?> = MutableStateFlow(null)

    private val _keyword get() = keyword as MutableStateFlow
    private val _searchResult get() = searchResult as MutableStateFlow
    private val _typeFilter get() = typeFilter as MutableStateFlow
    private val _searchHistory get() = searchHistory as MutableStateFlow
    private val _currentPage get() = currentPage as MutableStateFlow
    private val _isLoadingMore get() = isLoadingMore as MutableStateFlow
    private val _isLoading get() = isLoading as MutableStateFlow
    private val _error get() = error as MutableStateFlow

    /**
     * 执行搜索（API-14）。
     */
    fun search(keyword: String, type: String? = null, page: Int = 1) {
        _keyword.value = keyword
        _typeFilter.value = type
        _currentPage.value = page
        viewModelScope.launch {
            if (page == 1) {
                _isLoading.value = true
            } else {
                _isLoadingMore.value = true
            }
            _error.value = null
            try {
                val result = searchRepository.search(keyword, type, page)
                if (page == 1) {
                    _searchResult.value = result
                } else {
                    val existing = _searchResult.value
                    if (existing != null) {
                        val merged = existing.copy(
                            list = existing.list + result.list,
                            total = result.total
                        )
                        _searchResult.value = merged
                    }
                }
                // 记录搜索历史
                loadSearchHistory()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
                _isLoadingMore.value = false
            }
        }
    }

    /**
     * 高级检索（API-15）。
     */
    fun advancedSearch(
        domainId: String? = null,
        courseId: String? = null,
        bookId: String? = null,
        type: String? = null,
        keyword: String? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = searchRepository.advancedSearch(
                    domainId = domainId,
                    courseId = courseId,
                    bookId = bookId,
                    type = type,
                    keyword = keyword
                )
                _searchResult.value = result
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 加载搜索历史（API-16，去重 ≤10 条）。
     */
    fun loadSearchHistory() {
        viewModelScope.launch {
            try {
                val history = searchRepository.getSearchHistory()
                _searchHistory.value = searchRepository.deduplicateHistory(history)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    /**
     * 懒加载下一页（MFR-04.4）。
     */
    fun loadMore() {
        val current = _keyword.value
        if (current.isBlank()) return
        val nextPage = _currentPage.value + 1
        search(current, _typeFilter.value, nextPage)
    }

    /**
     * 类型筛选（FR-04.3）。
     */
    fun setTypeFilter(type: String?) {
        _typeFilter.value = type
        if (_keyword.value.isNotBlank()) {
            search(_keyword.value, type, 1)
        }
    }
}
