package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.SearchBar as M3SearchBar
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.RefreshContainer
import com.ckq.mobile.viewmodel.DomainViewModel

/**
 * 领域列表页（AND-T-027）
 * 领域列表（下拉刷新、领域卡片网格、按领域名称检索、路径≤4步）。
 * 满足 FR-01.1、MFR-01.1。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DomainListPage(
    routerUtil: RouterUtil,
    viewModel: DomainViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val domains by viewModel.domainList.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "领域查询") })
        }
    ) { padding ->
        RefreshContainer(
            onRefresh = { viewModel.loadDomains() },
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            if (error != null) {
                EmptyState(message = error ?: "加载失败")
            } else if (domains.isEmpty() && !isLoading) {
                EmptyState(message = "暂无领域数据")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(domains, key = { it.领域标识 }) { domain ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .clickable { routerUtil.navigateDomainTree(domain.领域标识) },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = domain.领域名称,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = domain.领域描述,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    text = if (domain.上架状态 == "上架") "上架中" else "已下架",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
