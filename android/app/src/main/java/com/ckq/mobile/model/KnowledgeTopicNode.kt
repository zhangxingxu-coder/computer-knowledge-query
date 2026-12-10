package com.ckq.mobile.model

/**
 * 知识主题树节点（design.md §6.2.5）
 * 字段名与后端 @JsonProperty 严格一致。
 * 递归树结构。
 */
data class KnowledgeTopicNode(
    val 主题标识: String,
    val 主题名称: String,
    val 层级: Int,
    val 子主题: List<KnowledgeTopicNode>,
    val 知识点: List<KnowledgePointRefDTO>
)
