package com.ckq.mobile.model

/**
 * 课程章节树节点（design.md §6.2.6）
 * 字段名与后端 @JsonProperty 严格一致。
 * 递归树结构，含章节内容。
 */
data class CourseChapterNode(
    val 章节标识: String,
    val 章节标题: String,
    val 层级: Int,
    val 章节内容: String,
    val 子章节: List<CourseChapterNode>
)
