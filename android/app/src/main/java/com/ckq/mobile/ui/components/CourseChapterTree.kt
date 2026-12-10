package com.ckq.mobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.CourseChapterNode

/**
 * 课程章节树（design.md §5.2.2）
 * 可折叠章节树，手势导航（MFR-02.2）。
 */
@Composable
fun CourseChapterTree(
    nodes: List<CourseChapterNode>,
    expandedChapters: Set<String>,
    onToggleChapter: (String) -> Unit,
    onChapterClick: (CourseChapterNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = flattenChapterTree(nodes, level = 0, expandedChapters)
    androidx.compose.foundation.lazy.LazyColumn(modifier = modifier) {
        items(entries, key = { it.章节标识 }) { node ->
            val isExpanded = expandedChapters.contains(node.章节标识)
            Text(
                text = "${if (isExpanded) "▼" else "▶"} ${node.章节标题}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .padding(start = node.层级 * 24.dp + 8.dp, top = 8.dp, bottom = 8.dp)
                    .clickable { onToggleChapter(node.章节标识) }
            )
            if (node.章节内容.isNotEmpty()) {
                Text(
                    text = node.章节内容.take(100),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(start = node.层级 * 24.dp + 16.dp, bottom = 4.dp)
                        .clickable { onChapterClick(node) }
                )
            }
        }
    }
}

private data class ChapterEntry(
    val 章节标识: String,
    val 章节标题: String,
    val 层级: Int,
    val 章节内容: String
)

private fun flattenChapterTree(
    nodes: List<CourseChapterNode>,
    level: Int,
    expandedChapters: Set<String>
): List<ChapterEntry> {
    val result = mutableListOf<ChapterEntry>()
    for (node in nodes) {
        result.add(
            ChapterEntry(
                章节标识 = node.章节标识,
                章节标题 = node.章节标题,
                层级 = level,
                章节内容 = node.章节内容
            )
        )
        if (expandedChapters.contains(node.章节标识)) {
            result.addAll(flattenChapterTree(node.子章节, level + 1, expandedChapters))
        }
    }
    return result
}
