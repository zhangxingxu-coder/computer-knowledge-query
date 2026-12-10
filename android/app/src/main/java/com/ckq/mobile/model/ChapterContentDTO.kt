package com.ckq.mobile.model

/**
 * 章节内容 DTO（design.md §6.2.8）
 * 字段名与后端 @JsonProperty 严格一致。
 *
 * 注：后端 ChapterContentDTO.bookId 无 @JsonProperty，JSON 字段名为英文字段 bookId。
 * design.md §6.2.8 遗漏此字段，按 critical 约束 #1（字段名与后端 @JsonProperty 严格一致）补全。
 */
data class ChapterContentDTO(
    val 章节标识: String,
    val bookId: String,
    val 章节标题: String,
    val 正文HTML: String,
    val 高亮片段: List<String>,
    val 面包屑: List<BreadcrumbItem>
)
