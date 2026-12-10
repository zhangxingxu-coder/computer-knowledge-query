package com.ckq.mobile.model

/**
 * 用户 DTO（design.md §6.2.13）
 * 字段名与后端 @JsonProperty 严格一致。
 */
data class UserDTO(
    val 用户标识: String,
    val 账号: String,
    val 角色: String,
    val 状态: String,
    val 创建时间: String
)

/**
 * 创建用户请求（design.md §6.2.13）
 * 后端 CreateUserRequest 无 @JsonProperty，英文字段 username/password/role。
 */
data class CreateUserRequest(
    val username: String,
    val password: String,
    val role: String
)

/**
 * 上架状态更新请求（design.md §6.2.14）
 * 后端 StatusUpdateRequest.status 无 @JsonProperty，英文字段 status。
 */
data class StatusUpdateRequest(
    val status: String
)
