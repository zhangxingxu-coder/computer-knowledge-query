package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.KnowledgePointDetailDTO

/**
 * 知识点详情视图（design.md §5.1.2）
 * 展示定义、核心概念、原理、示例。
 */
@Composable
fun KnowledgePointDetailView(
    detail: KnowledgePointDetailDTO,
    keyword: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = detail.知识点标题,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = detail.知识内容正文,
            style = MaterialTheme.typography.bodyMedium
        )
        if (detail.核心概念标签.isNotEmpty()) {
            Text(
                text = "核心概念: ${detail.核心概念标签.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
