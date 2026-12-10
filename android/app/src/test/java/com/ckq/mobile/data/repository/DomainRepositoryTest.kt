package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.DomainDTO
import com.ckq.mobile.model.KnowledgePointDetailDTO
import com.ckq.mobile.model.KnowledgeTopicNode
import com.ckq.mobile.model.KnowledgePointRefDTO
import com.ckq.mobile.model.BreadcrumbItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import kotlin.test.assertFailsWith
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify
import org.mockito.kotlin.any
import org.mockito.kotlin.never

/**
 * 领域知识 Repository 单元测试（AND-T-046）
 * 验证 API 调用、字段映射、离线缓存策略（FR-01.1~01.6, MFR-01.4）
 * mock ApiClient + OfflineCacheRepository + ErrorHandler
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DomainRepositoryTest {

    private val apiClient: ApiClient = mock<ApiClient>()
    private val offlineCacheRepository: OfflineCacheRepository = mock<OfflineCacheRepository>()
    private val errorHandler: ErrorHandler = mock<ErrorHandler>()
    private val repository = DomainRepository(apiClient, offlineCacheRepository, errorHandler)

    @Test
    fun getDomains_returnsListFromPageResult() = runTest {
        val domains = listOf(
            DomainDTO("d1", "操作系统", "desc", 1, "上架"),
            DomainDTO("d2", "计算机网络", "desc", 2, "上架")
        )
        whenever(apiClient.api.getDomains()).thenReturn(com.ckq.mobile.data.service.PageResult(2, domains))

        val result = repository.getDomains()

        assertEquals(2, result.size)
        assertEquals("操作系统", result[0].领域名称)
    }

    @Test
    fun getDomains_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.NetworkException("timeout")
        whenever(apiClient.api.getDomains()).thenThrow(RuntimeError("network"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        val thrown = assertFailsWith<ErrorHandler.AppException.NetworkException> {
            repository.getDomains()
        }
        assertEquals("timeout", thrown.userMessage)
    }

    @Test
    fun getDomain_returnsSingleDto() = runTest {
        val dto = DomainDTO("d1", "操作系统", "desc", 1, "上架")
        whenever(apiClient.api.getDomain("d1")).thenReturn(dto)

        val result = repository.getDomain("d1")
        assertEquals("d1", result.领域标识)
        assertEquals("操作系统", result.领域名称)
    }

    @Test
    fun getTopicTree_returnsNodeList() = runTest {
        val nodes = listOf(
            KnowledgeTopicNode("t1", "进程管理", 1, emptyList(), emptyList())
        )
        whenever(apiClient.api.getTopicTree("d1")).thenReturn(nodes)

        val result = repository.getTopicTree("d1")
        assertEquals(1, result.size)
        assertEquals("进程管理", result[0].主题名称)
    }

    @Test
    fun getKnowledgePoint_returnsDetail() = runTest {
        val detail = KnowledgePointDetailDTO(
            知识点标识 = "kp1", 知识点标题 = "进程同步",
            所属领域标识 = "d1", 所属领域名称 = "操作系统",
            所属课程标识 = null, 知识内容正文 = "正文",
            核心概念标签 = listOf("进程"),
            面包屑路径 = listOf(BreadcrumbItem("domain", "d1", "操作系统")),
            关联知识点列表 = listOf(KnowledgePointRefDTO("kp2", "死锁", "d1", "操作系统"))
        )
        // 缓存未命中
        whenever(offlineCacheRepository.getKnowledgePointCache("kp1")).thenReturn(null)
        whenever(apiClient.api.getKnowledgePoint("kp1")).thenReturn(detail)

        val result = repository.getKnowledgePoint("kp1")
        assertEquals("kp1", result.知识点标识)
        assertEquals("进程同步", result.知识点标题)
        // 验证写入缓存
        verify(offlineCacheRepository).saveKnowledgePointCache(any())
    }

    @Test
    fun getKnowledgePoint_cacheHit_returnsCached() = runTest {
        val cache = com.ckq.mobile.model.KnowledgePointCache(
            知识点标识 = "kp1", 知识点标题 = "进程同步",
            所属领域标识 = "d1", 所属领域名称 = "操作系统",
            所属课程标识 = null, 知识内容正文 = "正文",
            核心概念标签 = "[]", 面包屑路径 = "[]",
            关联知识点列表 = "[]", 缓存时间 = 1L, 缓存来源 = "online"
        )
        whenever(offlineCacheRepository.getKnowledgePointCache("kp1")).thenReturn(cache)

        val result = repository.getKnowledgePoint("kp1")
        assertEquals("kp1", result.知识点标识)
        // 缓存命中时不调用网络
        verify(apiClient.api, never()).getKnowledgePoint(any())
    }

    @Test
    fun getKnowledgePoint_networkFailure_cacheMiss_throws() = runTest {
        val error = ErrorHandler.AppException.NetworkException("timeout")
        whenever(offlineCacheRepository.getKnowledgePointCache("kp1")).thenReturn(null)
        whenever(apiClient.api.getKnowledgePoint("kp1")).thenThrow(RuntimeError("network"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.NetworkException> {
            repository.getKnowledgePoint("kp1")
        }
    }
}