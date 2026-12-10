package com.ckq.mobile.model

/**
 * 阅读进度 DTO（design.md §6.2.9）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class ReadingProgressDTO(
    val 记录标识: String,
    val 用户标识: String,
    val 著作标识: String,
    val 最后章节标识: String,
    val 更新时间: String
)

/**
 * 阅读进度更新请求（design.md §6.2.9）
 * 后端 ReadingProgressUpdateRequest.lastChapterId 无 @JsonProperty，
 * JSON 字段名为英文字段 lastChapterId（design.md §6.2.9 误写为"最后章节标识"，
 * 按 critical 约束 #1 以后端 @JsonProperty 为准）。
 */
data class ReadingProgressUpdateRequest(
    val lastChapterId: String
)

/**
 * 阅读进度更新响应（design.md §6.2.9）
 */
data class ReadingProgressUpdateResponse(
    val 记录标识: String
)
