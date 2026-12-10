package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.BreadcrumbItem

/**
 * 面包屑导航（AND-T-019）
 * 显示领域→主题→子主题→知识点面包屑路径（FR-01.4）。
 */
@Composable
fun BreadcrumbNav(
    items: List<BreadcrumbItem>,
    modifier: Modifier = Modifier,
    onItemClick: (BreadcrumbItem) -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        items.forEachIndexed { index, item ->
            Surface(
                onClick = { onItemClick(item) },
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            if (index < items.size - 1) {
                Text(
                    text = " › ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
        }
    }
}
