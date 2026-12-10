package com.ckq.mobile.model

/**
 * 课程 DTO（design.md §6.2.2）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class CourseDTO(
    val 课程标识: String,
    val 课程名称: String,
    val 所属专业标识: String,
    val 课程描述: String,
    val 课程排序: Int
)
