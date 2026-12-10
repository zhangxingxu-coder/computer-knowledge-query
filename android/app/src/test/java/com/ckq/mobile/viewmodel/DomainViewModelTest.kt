package com.ckq.mobile.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.ckq.mobile.data.repository.DomainRepository
import com.ckq.mobile.model.DomainDTO
import com.ckq.mobile.model.KnowledgePointDetailDTO
import com.ckq.mobile.model.KnowledgePointRefDTO
import com.ckq.mobile.model.KnowledgeTopicNode
import com.ckq.mobile.model.BreadcrumbItem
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
 * 领域知识 ViewModel 单元测试（AND-T-046）
 * 验证领域列表加载、主题树展开/折叠、知识点详情（FR-01.1~01.6, MFR-01.1~01.4）
 * mock DomainRepository，不发起真实 HTTP 请求
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DomainViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var domainRepository: DomainRepository
    private lateinit var viewModel: DomainViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        domainRepository = mock<DomainRepository>()
        viewModel = DomainViewModel(domainRepository)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadDomains_success_updatesDomainList() = kotlinx.coroutines.test.runTest {
        val domains = listOf(
            DomainDTO("d1", "操作系统", "desc", 1, "上架"),
            DomainDTO("d2", "计算机网络", "desc", 2, "上架")
        )
        whenever(domainRepository.getDomains()).thenReturn(domains)

        viewModel.loadDomains()
        advanceUntilIdle()

        assertEquals(2, viewModel.domainList.value.size)
        assertEquals("操作系统", viewModel.domainList.value[0].领域名称)
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun loadDomains_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(domainRepository.getDomains()).thenThrow(RuntimeError("网络错误"))

        viewModel.loadDomains()
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("网络错误") == true)
        assertFalse(viewModel.isLoading.value)
        assertTrue(viewModel.domainList.value.isEmpty())
    }

    @Test
    fun loadDomains_setsLoadingState() = kotlinx.coroutines.test.runTest {
        whenever(domainRepository.getDomains()).thenReturn(emptyList())

        viewModel.loadDomains()
        // 加载完成后 isLoading 应为 false
        advanceUntilIdle()
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadTopicTree_success_updatesTopicTree() = kotlinx.coroutines.test.runTest {
        val tree = listOf(
            KnowledgeTopicNode("t1", "进程管理", 1, emptyList(), emptyList())
        )
        whenever(domainRepository.getTopicTree("d1")).thenReturn(tree)

        viewModel.loadTopicTree("d1")
        advanceUntilIdle()

        assertEquals(1, viewModel.topicTree.value.size)
        assertEquals("进程管理", viewModel.topicTree.value[0].主题名称)
        assertEquals("d1", viewModel.currentDomainId)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadTopicTree_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(domainRepository.getTopicTree("d1")).thenThrow(RuntimeError("领域不存在"))

        viewModel.loadTopicTree("d1")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("领域不存在") == true)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadKnowledgePoint_success_updatesDetail() = kotlinx.coroutines.test.runTest {
        val detail = KnowledgePointDetailDTO(
            知识点标识 = "kp1",
            知识点标题 = "进程同步",
            所属领域标识 = "d1",
            所属领域名称 = "操作系统",
            所属课程标识 = null,
            知识内容正文 = "正文",
            核心概念标签 = listOf("进程", "同步"),
            面包屑路径 = listOf(BreadcrumbItem("domain", "d1", "操作系统")),
            关联知识点列表 = listOf(KnowledgePointRefDTO("kp2", "死锁", "d1", "操作系统"))
        )
        whenever(domainRepository.getKnowledgePoint("kp1")).thenReturn(detail)

        viewModel.loadKnowledgePoint("kp1")
        advanceUntilIdle()

        assertNotNull(viewModel.knowledgePointDetail.value)
        assertEquals("进程同步", viewModel.knowledgePointDetail.value!!.知识点标题)
        assertEquals(1, viewModel.knowledgePointDetail.value!!.关联知识点列表.size)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadKnowledgePoint_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(domainRepository.getKnowledgePoint("kp1")).thenThrow(RuntimeError("知识点不存在"))

        viewModel.loadKnowledgePoint("kp1")
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("知识点不存在") == true)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun toggleTopic_addsTopicToExpanded() {
        viewModel.toggleTopic("t1")
        assertTrue(viewModel.expandedTopics.value.contains("t1"))
        assertEquals(1, viewModel.expandedTopics.value.size)
    }

    @Test
    fun toggleTopic_removesTopicFromExpanded() {
        viewModel.toggleTopic("t1")
        viewModel.toggleTopic("t1")
        assertFalse(viewModel.expandedTopics.value.contains("t1"))
        assertEquals(0, viewModel.expandedTopics.value.size)
    }

    @Test
    fun toggleTopic_managesMultipleTopics() {
        viewModel.toggleTopic("t1")
        viewModel.toggleTopic("t2")
        assertEquals(2, viewModel.expandedTopics.value.size)
        viewModel.toggleTopic("t1")
        assertEquals(1, viewModel.expandedTopics.value.size)
        assertTrue(viewModel.expandedTopics.value.contains("t2"))
    }

    @Test
    fun getAdjacentKnowledgePoint_returnsNullWhenNoDetail() {
        val result = viewModel.getAdjacentKnowledgePoint("kp1", 1)
        assertNull(result)
    }

    @Test
    fun getAdjacentKnowledgePoint_returnsNextInRelated() = kotlinx.coroutines.test.runTest {
        val detail = KnowledgePointDetailDTO(
            知识点标识 = "kp1",
            知识点标题 = "进程同步",
            所属领域标识 = "d1",
            所属领域名称 = "操作系统",
            所属课程标识 = null,
            知识内容正文 = "正文",
            核心概念标签 = emptyList(),
            面包屑路径 = emptyList(),
            关联知识点列表 = listOf(
                KnowledgePointRefDTO("kp1", "进程同步", "d1", "操作系统"),
                KnowledgePointRefDTO("kp2", "死锁", "d1", "操作系统"),
                KnowledgePointRefDTO("kp3", "饥饿", "d1", "操作系统")
            )
        )
        whenever(domainRepository.getKnowledgePoint("kp1")).thenReturn(detail)
        viewModel.loadKnowledgePoint("kp1")
        advanceUntilIdle()

        val next = viewModel.getAdjacentKnowledgePoint("kp1", 1)
        assertNotNull(next)
        assertEquals("kp2", next!!.知识点标识)
    }

    @Test
    fun getAdjacentKnowledgePoint_returnsNullAtEnd() = kotlinx.coroutines.test.runTest {
        val detail = KnowledgePointDetailDTO(
            知识点标识 = "kp3",
            知识点标题 = "饥饿",
            所属领域标识 = "d1",
            所属领域名称 = "操作系统",
            所属课程标识 = null,
            知识内容正文 = "正文",
            核心概念标签 = emptyList(),
            面包屑路径 = emptyList(),
            关联知识点列表 = listOf(
                KnowledgePointRefDTO("kp1", "进程同步", "d1", "操作系统"),
                KnowledgePointRefDTO("kp2", "死锁", "d1", "操作系统"),
                KnowledgePointRefDTO("kp3", "饥饿", "d1", "操作系统")
            )
        )
        whenever(domainRepository.getKnowledgePoint("kp3")).thenReturn(detail)
        viewModel.loadKnowledgePoint("kp3")
        advanceUntilIdle()

        val next = viewModel.getAdjacentKnowledgePoint("kp3", 1)
        assertNull(next)
    }

    @Test
    fun getAdjacentKnowledgePoint_returnsFirstWhenCurrentNotFound() = kotlinx.coroutines.test.runTest {
        val detail = KnowledgePointDetailDTO(
            知识点标识 = "kp1",
            知识点标题 = "进程同步",
            所属领域标识 = "d1",
            所属领域名称 = "操作系统",
            所属课程标识 = null,
            知识内容正文 = "正文",
            核心概念标签 = emptyList(),
            面包屑路径 = emptyList(),
            关联知识点列表 = listOf(
                KnowledgePointRefDTO("kp2", "死锁", "d1", "操作系统")
            )
        )
        whenever(domainRepository.getKnowledgePoint("kp1")).thenReturn(detail)
        viewModel.loadKnowledgePoint("kp1")
        advanceUntilIdle()

        // currentId 不在关联列表中，direction>0 返回第一个
        val result = viewModel.getAdjacentKnowledgePoint("kp999", 1)
        assertNotNull(result)
        assertEquals("kp2", result!!.知识点标识)
    }
}