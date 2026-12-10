package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.model.KnowledgePointRefDTO
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.KnowledgeTopicTree
import com.ckq.mobile.viewmodel.DomainViewModel

/**
 * 领域知识树页（AND-T-028）
 * 领域知识树（可折叠、展开/折叠记忆 MFR-01.2）。
 * 满足 FR-01.2、MFR-01.2。
 */
@Composable
fun DomainTreePage(
    routerUtil: RouterUtil,
    domainId: String,
    viewModel: DomainViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val topicTree by viewModel.topicTree.collectAsState(emptyList())
    val expandedTopics by viewModel.expandedTopics.collectAsState(emptySet())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    // 首次加载主题树
    androidx.compose.runtime.LaunchedEffect(domainId) {
        viewModel.loadTopicTree(domainId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "知识结构") })
        }
    ) { padding ->
        if (error != null) {
            EmptyState(message = error ?: "加载失败", modifier = Modifier.padding(padding))
        } else if (topicTree.isEmpty() && !isLoading) {
            EmptyState(message = "暂无知识结构", modifier = Modifier.padding(padding))
        } else {
            KnowledgeTopicTree(
                nodes = topicTree,
                expandedTopics = expandedTopics,
                onToggleTopic = { viewModel.toggleTopic(it) },
                onKnowledgePointClick = { kp -> routerUtil.navigateKnowledgePointDetail(kp.知识点标识) },
                modifier = Modifier.padding(padding).fillMaxSize()
            )
        }
    }
}
