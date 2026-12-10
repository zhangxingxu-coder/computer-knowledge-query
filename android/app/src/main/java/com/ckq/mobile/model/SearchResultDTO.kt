package com.ckq.mobile.model

/**
 * 搜索结果项（design.md §6.2.10）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class SearchResultItem(
    val 内容类型: String,
    val 标识: String,
    val 标题: String,
    val 摘要: String,
    val 高亮片段: String,
    val 领域标识: String,
    val 相关度评分: Float
)

/**
 * 搜索推荐结果（design.md §6.2.10）
 * 后端 SuggestResult 无 @JsonProperty，英文字段 hotKeywords/relatedDomains。
 */
data class SuggestResult(
    val hotKeywords: List<String>,
    val relatedDomains: List<RelatedDomainDTO>
)

/**
 * 相关领域 DTO（design.md §6.2.10）
 * 后端 RelatedDomainDTO 无 @JsonProperty，英文字段 domainId/domainName。
 */
data class RelatedDomainDTO(
    val domainId: String,
    val domainName: String
)

/**
 * 搜索结果 DTO（design.md §6.2.10）
 * total/list/suggest 为英文字段（后端无 @JsonProperty），高亮关键词为中文字段。
 */
data class SearchResultDTO(
    val total: Long,
    val list: List<SearchResultItem>,
    val 高亮关键词: String,
    val suggest: SuggestResult?
)
