package com.ckq.mobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.BookChapterNode

/**
 * 可折叠目录树（design.md §5.3.2）
 * 点击跳转任意章节（FR-03.4）。
 */
@Composable
fun BookCatalogTree(
    nodes: List<BookChapterNode>,
    onChapterClick: (String) -> Unit,
    expandedChapters: Set<String> = emptySet(),
    onToggleChapter: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val entries = flattenCatalog(nodes, level = 0, expandedChapters)
    androidx.compose.foundation.lazy.LazyColumn(modifier = modifier) {
        items(entries, key = { it.章节标识 }) { entry ->
            val isExpanded = expandedChapters.contains(entry.章节标识)
            Text(
                text = "${if (entry.hasChildren && isExpanded) "▼" else if (entry.hasChildren) "▶" else "•"} ${entry.章节标题}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(start = entry.层级 * 24.dp + 8.dp, top = 6.dp, bottom = 6.dp)
                    .clickable {
                        if (entry.hasChildren) onToggleChapter(entry.章节标识)
                        else onChapterClick(entry.章节标识)
                    }
            )
        }
    }
}

private data class CatalogEntry(
    val 章节标识: String,
    val 章节标题: String,
    val 层级: Int,
    val hasChildren: Boolean
)

private fun flattenCatalog(
    nodes: List<BookChapterNode>,
    level: Int,
    expandedChapters: Set<String>
): List<CatalogEntry> {
    val result = mutableListOf<CatalogEntry>()
    for (node in nodes) {
        val hasChildren = node.子章节.isNotEmpty()
        result.add(
            CatalogEntry(
                章节标识 = node.章节标识,
                章节标题 = node.章节标题,
                层级 = level,
                hasChildren = hasChildren
            )
        )
        if (hasChildren && expandedChapters.contains(node.章节标识)) {
            result.addAll(flattenCatalog(node.子章节, level + 1, expandedChapters))
        }
    }
    return result
}
