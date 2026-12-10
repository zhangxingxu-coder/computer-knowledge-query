package com.ckq.mobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.KnowledgePointRefDTO
import com.ckq.mobile.model.KnowledgeTopicNode

/**
 * 树节点扁平化条目。
 */
private sealed class TopicTreeEntry {
    data class Topic(
        val topicId: String,
        val topicName: String,
        val level: Int,
        val hasChildren: Boolean,
        val isExpanded: Boolean
    ) : TopicTreeEntry()

    data class KnowledgePoint(
        val ref: KnowledgePointRefDTO,
        val level: Int
    ) : TopicTreeEntry()
}

/**
 * 知识主题树（AND-T-019）
 * 可折叠树形列表，点击节点展开/折叠子主题，记忆展开/折叠状态（MFR-01.2）。
 */
@Composable
fun KnowledgeTopicTree(
    nodes: List<KnowledgeTopicNode>,
    expandedTopics: Set<String>,
    onToggleTopic: (String) -> Unit,
    onKnowledgePointClick: (KnowledgePointRefDTO) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = flattenTopicTree(nodes, level = 0, expandedTopics)
    LazyColumn(modifier = modifier) {
        items(entries, key = { entry ->
            when (entry) {
                is TopicTreeEntry.Topic -> "topic_${entry.topicId}"
                is TopicTreeEntry.KnowledgePoint -> "kp_${entry.ref.知识点标识}"
            }
        }) { entry ->
            when (entry) {
                is TopicTreeEntry.Topic -> {
                    Text(
                        text = "${if (entry.isExpanded) "▼" else "▶"} ${entry.topicName}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .padding(start = entry.level * 24.dp + 8.dp, top = 8.dp, bottom = 8.dp)
                            .clickable { onToggleTopic(entry.topicId) }
                    )
                }
                is TopicTreeEntry.KnowledgePoint -> {
                    Text(
                        text = "• ${entry.ref.知识点标题}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = entry.level * 24.dp + 16.dp, top = 4.dp, bottom = 4.dp)
                            .clickable { onKnowledgePointClick(entry.ref) }
                    )
                }
            }
        }
    }
}

/**
 * 递归展开主题树为扁平列表，仅包含当前展开的节点。
 */
private fun flattenTopicTree(
    nodes: List<KnowledgeTopicNode>,
    level: Int,
    expandedTopics: Set<String>
): List<TopicTreeEntry> {
    val result = mutableListOf<TopicTreeEntry>()
    for (node in nodes) {
        val isExpanded = expandedTopics.contains(node.主题标识)
        result.add(
            TopicTreeEntry.Topic(
                topicId = node.主题标识,
                topicName = node.主题名称,
                level = level,
                hasChildren = node.子主题.isNotEmpty() || node.知识点.isNotEmpty(),
                isExpanded = isExpanded
            )
        )
        if (isExpanded) {
            result.addAll(flattenTopicTree(node.子主题, level + 1, expandedTopics))
            for (kp in node.知识点) {
                result.add(TopicTreeEntry.KnowledgePoint(kp, level + 1))
            }
        }
    }
    return result
}
