package com.ckq.mobile.model

/**
 * 统一错误响应（design.md §6.2.16）
 * 后端 ErrorResponse 全部字段无 @JsonProperty，英文字段 code/message/details。
 * details 为 object | null，此处以 String? 类型安全表示（禁止 Any）。
 */
data class ErrorResponse(
    val code: String,
    val message: String,
    val details: String?
)
