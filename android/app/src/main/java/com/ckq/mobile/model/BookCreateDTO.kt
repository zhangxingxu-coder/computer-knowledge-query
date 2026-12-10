package com.ckq.mobile.model

/**
 * 著作创建 DTO（design.md §6.2.14）
 * 后端 BookCreateDTO 全部字段无 @JsonProperty，英文字段名。
 */
data class BookCreateDTO(
    val title: String,
    val author: String,
    val summary: String,
    val domainId: String,
    val coverImageId: String?,
    val status: String
)

/**
 * 著作章节创建 DTO（design.md §6.2.14）
 * 后端 BookChapterCreateDTO 全部字段无 @JsonProperty，英文字段名。
 */
data class BookChapterCreateDTO(
    val title: String,
    val level: Int,
    val parentChapterId: String?,
    val content: String,
    val sortOrder: Int
)
