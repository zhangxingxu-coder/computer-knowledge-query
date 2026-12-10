package com.ckq.mobile.model

/**
 * 搜索历史 DTO（design.md §6.2.10）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class SearchHistoryDTO(
    val 记录标识: String,
    val 用户标识: String,
    val 关键词: String,
    val 搜索时间: String
)

/**
 * 搜索历史列表响应（design.md §6.2.10）
 * 后端 SearchHistoryListDTO.list 无 @JsonProperty，英文字段 list。
 */
data class SearchHistoryListDTO(
    val list: List<SearchHistoryDTO>
)
