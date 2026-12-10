package com.ckq.mobile.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ckq.mobile.data.repository.DomainRepository
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.DomainDTO
import com.ckq.mobile.model.KnowledgePointDetailDTO
import com.ckq.mobile.model.KnowledgePointRefDTO
import com.ckq.mobile.model.KnowledgeTopicNode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 领域知识 ViewModel（AND-T-029）
 * 实现领域知识状态管理，StateFlow 响应式。
 * 满足 FR-01.1~FR-01.6、MFR-01.1~01.4。
 */
@HiltViewModel
class DomainViewModel @Inject constructor(
    private val domainRepository: DomainRepository
) : ViewModel() {

    // 领域列表
    val domainList: StateFlow<List<DomainDTO>> = MutableStateFlow(emptyList())
    // 主题树
    val topicTree: StateFlow<List<KnowledgeTopicNode>> = MutableStateFlow(emptyList())
    // 知识点详情
    val knowledgePointDetail: StateFlow<KnowledgePointDetailDTO?> = MutableStateFlow(null)
    // 展开的主题标识集合（MFR-01.2 记忆展开/折叠）
    val expandedTopics: StateFlow<Set<String>> = MutableStateFlow(emptySet())
    // 加载状态
    val isLoading: StateFlow<Boolean> = MutableStateFlow(false)
    // 错误状态
    val error: StateFlow<String?> = MutableStateFlow(null)

    // 当前领域标识
    var currentDomainId: String by mutableStateOf("")
        private set

    /**
     * 加载领域列表（API-01，MFR-01.1 下拉刷新）。
     */
    fun loadDomains() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val domains = domainRepository.getDomains()
                (_domainList as MutableStateFlow).value = domains
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 加载主题树（API-03）。
     */
    fun loadTopicTree(domainId: String) {
        currentDomainId = domainId
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val tree = domainRepository.getTopicTree(domainId)
                (_topicTree as MutableStateFlow).value = tree
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 加载知识点详情（API-04，含离线缓存 MFR-01.4）。
     */
    fun loadKnowledgePoint(knowledgePointId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val detail = domainRepository.getKnowledgePoint(knowledgePointId)
                (_knowledgePointDetail as MutableStateFlow).value = detail
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 切换主题展开/折叠状态（MFR-01.2）。
     */
    fun toggleTopic(topicId: String) {
        val current = _expandedTopics.value
        val newSet = if (current.contains(topicId)) {
            current - topicId
        } else {
            current + topicId
        }
        (_expandedTopics as MutableStateFlow).value = newSet
    }

    /**
     * 获取同主题下上一个/下一个知识点（MFR-01.3 滑动切换）。
     * 简化实现：从关联知识点列表中取相邻项。
     */
    fun getAdjacentKnowledgePoint(currentId: String, direction: Int): KnowledgePointRefDTO? {
        val detail = _knowledgePointDetail.value ?: return null
        val related = detail.关联知识点列表
        val index = related.indexOfFirst { it.知识点标识 == currentId }
        if (index == -1) {
            return if (direction > 0 && related.isNotEmpty()) related[0] else null
        }
        val target = index + direction
        return if (target in related.indices) related[target] else null
    }

    // 内部 MutableStateFlow 引用（便于更新）
    private val _domainList get() = domainList as MutableStateFlow
    private val _topicTree get() = topicTree as MutableStateFlow
    private val _knowledgePointDetail get() = knowledgePointDetail as MutableStateFlow
    private val _expandedTopics get() = expandedTopics as MutableStateFlow
    private val _isLoading get() = isLoading as MutableStateFlow
    private val _error get() = error as MutableStateFlow
}
