package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.SearchResultItem

/**
 * 搜索结果列表（AND-T-024）
 * 结果卡片列表，分页懒加载（MFR-04.4）。
 */
@Composable
fun SearchResultList(
    results: List<SearchResultItem>,
    keyword: String?,
    onItemClick: (SearchResultItem) -> Unit,
    onLoadMore: () -> Unit,
    hasMore: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(results, key = { it.标识 + it.内容类型 }) { item ->
            SearchResultCard(
                item = item,
                keyword = keyword,
                onClick = onItemClick
            )
        }
        if (hasMore) {
            item {
                Text(
                    text = "加载更多…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }
    }
}
