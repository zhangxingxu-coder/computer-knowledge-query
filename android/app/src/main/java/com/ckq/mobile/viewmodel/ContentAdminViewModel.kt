package com.ckq.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ckq.mobile.data.repository.ContentAdminRepository
import com.ckq.mobile.model.AuditLog
import com.ckq.mobile.model.BookCreateDTO
import com.ckq.mobile.model.BookChapterCreateDTO
import com.ckq.mobile.model.KnowledgePointCreateDTO
import com.ckq.mobile.model.KnowledgePointUpdateDTO
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 内容管理 ViewModel（AND-T-041）
 * 实现内容管理状态管理，StateFlow 响应式。
 * 满足 FR-06.1~FR-06.4、MFR-06.1~06.5。
 */
@HiltViewModel
class ContentAdminViewModel @Inject constructor(
    private val contentAdminRepository: ContentAdminRepository
) : ViewModel() {

    val auditLogs: StateFlow<List<AuditLog>> = MutableStateFlow(emptyList())
    val isLoading: StateFlow<Boolean> = MutableStateFlow(false)
    val error: StateFlow<String?> = MutableStateFlow(null)
    val validationErrors: StateFlow<Map<String, String>> = MutableStateFlow(emptyMap())
    val lastCreatedId: StateFlow<String?> = MutableStateFlow(null)

    private val _auditLogs get() = auditLogs as MutableStateFlow
    private val _isLoading get() = isLoading as MutableStateFlow
    private val _error get() = error as MutableStateFlow
    private val _validationErrors get() = validationErrors as MutableStateFlow
    private val _lastCreatedId get() = lastCreatedId as MutableStateFlow

    /**
     * 知识点录入（API-20，FR-06.1/4）。
     */
    fun createKnowledgePoint(dto: KnowledgePointCreateDTO) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _validationErrors.value = emptyMap()
            try {
                val response = contentAdminRepository.createKnowledgePoint(dto)
                _lastCreatedId.value = response.标识
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 知识点编辑（API-21，FR-06.2）。
     */
    fun updateKnowledgePoint(knowledgePointId: String, dto: KnowledgePointUpdateDTO) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                contentAdminRepository.updateKnowledgePoint(knowledgePointId, dto)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 知识点上下架（API-22，MFR-06.5）。
     */
    fun updateKnowledgePointStatus(knowledgePointId: String, status: String) {
        viewModelScope.launch {
            try {
                contentAdminRepository.updateKnowledgePointStatus(knowledgePointId, status)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    /**
     * 著作录入（API-23）。
     */
    fun createBook(dto: BookCreateDTO) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = contentAdminRepository.createBook(dto)
                _lastCreatedId.value = response.标识
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 章节录入（API-24）。
     */
    fun createBookChapter(bookId: String, dto: BookChapterCreateDTO) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                contentAdminRepository.createBookChapter(bookId, dto)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 著作上下架（API-25，MFR-06.5）。
     */
    fun updateBookStatus(bookId: String, status: String) {
        viewModelScope.launch {
            try {
                contentAdminRepository.updateBookStatus(bookId, status)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    /**
     * 加载审计日志（API-26，NFR-03.4）。
     */
    fun loadAuditLogs() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _auditLogs.value = contentAdminRepository.getAuditLogs()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 字段校验（FR-06.4）。
     */
    fun validateKnowledgePoint(dto: KnowledgePointCreateDTO): Boolean {
        val errors = mutableMapOf<String, String>()
        if (dto.title.isBlank()) errors["title"] = "标题为必填项"
        if (dto.domainId.isBlank()) errors["domainId"] = "领域标识为必填项"
        if (dto.content.isBlank()) errors["content"] = "知识内容正文为必填项"
        _validationErrors.value = errors
        return errors.isEmpty()
    }
}
