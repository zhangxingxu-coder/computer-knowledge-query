package com.ckq.mobile.model

/**
 * 专业 DTO（design.md §6.2.2）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class MajorDTO(
    val 专业标识: String,
    val 专业名称: String,
    val 专业描述: String,
    val 专业排序: Int
)
