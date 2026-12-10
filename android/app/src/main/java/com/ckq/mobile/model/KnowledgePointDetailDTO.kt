package com.ckq.mobile.model

/**
 * 面包屑路径项（design.md §6.2.4）
 * 后端 BreadcrumbItem 无 @JsonProperty，英文字段名 type/id/name。
 */
data class BreadcrumbItem(
    val type: String,
    val id: String,
    val name: String
)

/**
 * 知识点引用 DTO（design.md §6.2.4）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class KnowledgePointRefDTO(
    val 知识点标识: String,
    val 知识点标题: String,
    val 所属领域标识: String,
    val 所属领域名称: String
)

/**
 * 知识点详情 DTO（design.md §6.2.4）
 * 字段名与后端 @JsonProperty 严格一致。
 * 含面包屑路径与关联知识点列表（FR-01.3/4/5）。
 */
data class KnowledgePointDetailDTO(
    val 知识点标识: String,
    val 知识点标题: String,
    val 所属领域标识: String,
    val 所属领域名称: String,
    val 所属课程标识: String?,
    val 知识内容正文: String,
    val 核心概念标签: List<String>,
    val 面包屑路径: List<BreadcrumbItem>,
    val 关联知识点列表: List<KnowledgePointRefDTO>
)
