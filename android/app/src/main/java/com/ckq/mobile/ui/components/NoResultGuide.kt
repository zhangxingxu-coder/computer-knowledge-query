package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.RelatedDomainDTO

/**
 * 无结果引导（AND-T-024）
 * 无结果提示 + 推荐词（FR-04.6）。
 */
@Composable
fun NoResultGuide(
    keyword: String,
    hotKeywords: List<String>,
    relatedDomains: List<RelatedDomainDTO>,
    onRecommendClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "未找到与「$keyword」相关内容",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (hotKeywords.isNotEmpty()) {
            Text(
                text = "热门搜索",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            hotKeywords.forEach { kw ->
                Text(
                    text = kw,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onRecommendClick(kw) }
                )
            }
        }
        if (relatedDomains.isNotEmpty()) {
            Text(
                text = "相关领域",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            relatedDomains.forEach { domain ->
                Text(
                    text = domain.domainName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onRecommendClick(domain.domainName) }
                )
            }
        }
    }
}
