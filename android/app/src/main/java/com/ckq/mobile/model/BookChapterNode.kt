package com.ckq.mobile.model

/**
 * 著作章节树节点（design.md §6.2.7）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class BookChapterNode(
    val 章节标识: String,
    val 章节标题: String,
    val 层级: Int,
    val 子章节: List<BookChapterNode>
)
