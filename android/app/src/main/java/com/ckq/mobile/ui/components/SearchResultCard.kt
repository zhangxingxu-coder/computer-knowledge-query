package com.ckq.mobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.SearchResultItem

/**
 * 搜索结果卡片（AND-T-024）
 * 点击跳转详情（MFR-04.3）。
 */
@Composable
fun SearchResultCard(
    item: SearchResultItem,
    keyword: String?,
    onClick: (SearchResultItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable { onClick(item) },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = item.标题,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = when (item.内容类型) {
                    "knowledge_point" -> "知识点"
                    "course" -> "课程"
                    "book_chapter" -> "著作章节"
                    else -> item.内容类型
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (item.高亮片段.isNotEmpty()) {
                HighlightFragmentView(
                    fragment = item.高亮片段,
                    keyword = keyword,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
