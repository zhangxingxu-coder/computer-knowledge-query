package com.ckq.mobile.model

/**
 * 登录请求（design.md §6.2.12）
 * 后端 LoginRequest 无 @JsonProperty，英文字段 username/password。
 */
data class LoginRequest(
    val username: String,
    val password: String
)

/**
 * 登录响应（design.md §6.2.12）
 * token 无 @JsonProperty（英文字段），用户标识/角色为中文字段。
 */
data class LoginResponse(
    val token: String,
    val 用户标识: String,
    val 角色: String
)
