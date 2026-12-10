package com.ckq.mobile.model

/**
 * 课程内检索结果 DTO（design.md §6.2.11）
 * 字段名与后端 @JsonProperty 严格一致。
 * courseId/domainId 无 @JsonProperty，英文字段。
 */
data class CourseSearchResultDTO(
    val 内容类型: String,
    val 标识: String,
    val 标题: String,
    val 摘要: String,
    val 高亮片段: String,
    val courseId: String,
    val domainId: String,
    val 相关度评分: Float
)
