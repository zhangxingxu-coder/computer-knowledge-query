package com.ckq.mobile.model

/**
 * 领域 DTO（design.md §6.2.1）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class DomainDTO(
    val 领域标识: String,
    val 领域名称: String,
    val 领域描述: String,
    val 领域排序: Int,
    val 上架状态: String
)
