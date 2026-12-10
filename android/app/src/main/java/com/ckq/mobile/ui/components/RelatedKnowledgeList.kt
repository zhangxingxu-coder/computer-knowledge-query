package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.KnowledgePointRefDTO

/**
 * 关联推荐列表（design.md §5.1.2）
 * 展示 ≥3 条跨领域关联知识点（FR-01.5）。
 */
@Composable
fun RelatedKnowledgeList(
    related: List<KnowledgePointRefDTO>,
    onRelatedClick: (KnowledgePointRefDTO) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Text(
                text = "相关知识点推荐",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp, top = 8.dp)
            )
        }
        items(related, key = { it.知识点标识 }) { ref ->
            Text(
                text = "• ${ref.知识点标题} [${ref.所属领域名称}]",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onRelatedClick(ref) }
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
    }
}
