package com.ckq.mobile.model

/**
 * 会话状态 DTO（design.md §6.2.12）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class SessionDTO(
    val 用户标识: String,
    val 角色: String,
    val 状态: String
)

/**
 * 通用成功响应（design.md §6.2.12）
 * 后端 SuccessResponse.success 无 @JsonProperty，英文字段 success。
 */
data class SuccessResponse(
    val success: Boolean
)

/**
 * 创建资源响应（design.md §6.2.12）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class IdResponse(
    val 标识: String
)
