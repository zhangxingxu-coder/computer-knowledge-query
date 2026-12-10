package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.model.SearchResultItem
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.SearchResultList
import com.ckq.mobile.ui.components.TypeFilter
import com.ckq.mobile.viewmodel.SearchViewModel

/**
 * 搜索结果页（AND-T-036）
 * 搜索结果展示（三索引结果分类筛选、关键词高亮、结果卡片、懒加载 MFR-04.4、无结果推荐）。
 * 满足 FR-04.1/2/3/7/8、MFR-04.2/4。
 */
@Composable
fun SearchResultPage(
    routerUtil: RouterUtil,
    keyword: String,
    typeFilter: String,
    viewModel: SearchViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val result by viewModel.searchResult.collectAsState(null)
    val isLoading by viewModel.isLoading.collectAsState(false)
    val isLoadingMore by viewModel.isLoadingMore.collectAsState(false)
    val error by viewModel.error.collectAsState(null)
    val currentType by viewModel.typeFilter.collectAsState(null)

    androidx.compose.runtime.LaunchedEffect(keyword) {
        if (keyword.isNotEmpty()) {
            viewModel.search(keyword)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "搜索结果") }) }
    ) { padding ->
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            TypeFilter(
                selectedType = currentType,
                onTypeSelected = { viewModel.setTypeFilter(it) },
                modifier = Modifier.padding(8.dp)
            )
            if (error != null) {
                EmptyState(message = error ?: "搜索失败", modifier = Modifier.fillMaxSize())
            } else if (result == null && !isLoading) {
                EmptyState(message = "输入关键词开始搜索", modifier = Modifier.fillMaxSize())
            } else if (result != null) {
                val r = result!!
                if (r.list.isEmpty()) {
                    // 无结果推荐（FR-04.6）
                    com.ckq.mobile.ui.components.NoResultGuide(
                        keyword = keyword,
                        hotKeywords = r.suggest?.hotKeywords ?: emptyList(),
                        relatedDomains = r.suggest?.relatedDomains ?: emptyList(),
                        onRecommendClick = { routerUtil.navigateSearchResult(it) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SearchResultList(
                        results = r.list,
                        keyword = r.高亮关键词,
                        onItemClick = { item -> onResultClick(routerUtil, item) },
                        onLoadMore = { viewModel.loadMore() },
                        hasMore = r.list.size < r.total,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

private fun onResultClick(routerUtil: RouterUtil, item: SearchResultItem) {
    when (item.内容类型) {
        "knowledge_point" -> routerUtil.navigateKnowledgePointDetail(item.标识)
        "book_chapter" -> {
            // 需要 bookId 和 chapterId，此处简化跳转至著作阅读页
            routerUtil.navigateBookReader(item.标识)
        }
        "course" -> routerUtil.navigateCourseChapter(item.标识)
    }
}
