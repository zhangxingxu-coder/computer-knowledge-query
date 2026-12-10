package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.ui.components.BreadcrumbNav
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.HighlightText
import com.ckq.mobile.ui.components.KnowledgePointDetailView
import com.ckq.mobile.ui.components.RelatedKnowledgeList
import com.ckq.mobile.ui.components.SwipePageDetector
import com.ckq.mobile.viewmodel.DomainViewModel

/**
 * 知识点详情页（AND-T-028）
 * 知识点详情（面包屑路径、知识内容正文渲染、关联知识点列表、滑动切换知识点 MFR-01.3）。
 * 满足 FR-01.3/4/5、MFR-01.3/4。
 */
@Composable
fun KnowledgePointDetailPage(
    routerUtil: RouterUtil,
    knowledgePointId: String,
    viewModel: DomainViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val detail by viewModel.knowledgePointDetail.collectAsState(null)
    val expandedTopics by viewModel.expandedTopics.collectAsState(emptySet())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    // 首次加载知识点详情
    androidx.compose.runtime.LaunchedEffect(knowledgePointId) {
        viewModel.loadKnowledgePoint(knowledgePointId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "知识点详情") })
        }
    ) { padding ->
        if (error != null) {
            EmptyState(message = error ?: "加载失败", modifier = Modifier.padding(padding))
        } else if (detail == null && !isLoading) {
            EmptyState(message = "暂无知识点内容", modifier = Modifier.padding(padding))
        } else if (detail != null) {
            val d = detail!!
            SwipePageDetector(
                onSwipeLeft = {
                    val next = viewModel.getAdjacentKnowledgePoint(d.知识点标识, 1)
                    if (next != null) routerUtil.navigateKnowledgePointDetail(next.知识点标识)
                },
                onSwipeRight = {
                    val prev = viewModel.getAdjacentKnowledgePoint(d.知识点标识, -1)
                    if (prev != null) routerUtil.navigateKnowledgePointDetail(prev.知识点标识)
                },
                modifier = Modifier.padding(padding).fillMaxSize()
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                ) {
                    // 面包屑导航（FR-01.4）
                    BreadcrumbNav(
                        items = d.面包屑路径,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    // 知识点详情视图（FR-01.3）
                    KnowledgePointDetailView(
                        detail = d,
                        modifier = Modifier.weight(1f)
                    )
                    // 关联知识点列表（FR-01.5，≥3 条）
                    RelatedKnowledgeList(
                        related = d.关联知识点列表,
                        onRelatedClick = { kp -> routerUtil.navigateKnowledgePointDetail(kp.知识点标识) },
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                }
            }
        }
    }
}
