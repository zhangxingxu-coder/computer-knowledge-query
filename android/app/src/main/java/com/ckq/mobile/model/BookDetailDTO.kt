package com.ckq.mobile.model

/**
 * 著作详情 DTO（design.md §6.2.7）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class BookDetailDTO(
    val 著作标识: String,
    val 书名: String,
    val 作者: String,
    val 简介: String,
    val 领域分类标识: String,
    val 领域分类名称: String,
    val 封面图标识: String?,
    val 上架状态: String,
    val 目录树: List<BookChapterNode>
)
