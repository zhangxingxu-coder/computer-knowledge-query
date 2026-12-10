package com.ckq.mobile.model

/**
 * 知识点创建 DTO（design.md §6.2.14）
 * 后端 KnowledgePointCreateDTO 全部字段无 @JsonProperty，英文字段名。
 */
data class KnowledgePointCreateDTO(
    val title: String,
    val domainId: String,
    val courseId: String?,
    val topicId: String?,
    val content: String,
    val conceptTags: List<String>,
    val relatedKnowledgePointIds: List<String>,
    val status: String
)

/**
 * 知识点更新 DTO（design.md §6.2.14）
 * 字段与 KnowledgePointCreateDTO 一致。
 */
data class KnowledgePointUpdateDTO(
    val title: String,
    val domainId: String,
    val courseId: String?,
    val topicId: String?,
    val content: String,
    val conceptTags: List<String>,
    val relatedKnowledgePointIds: List<String>,
    val status: String
)
