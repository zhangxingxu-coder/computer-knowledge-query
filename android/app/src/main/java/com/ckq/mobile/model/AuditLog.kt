package com.ckq.mobile.model

/**
 * 审计日志（design.md §6.2.15）
 * 字段名与后端 @JsonProperty 严格一致。
 * operatorId/operationType 无 @JsonProperty，英文字段。
 */
data class AuditLog(
    val 记录标识: String,
    val operatorId: String,
    val 操作人: String,
    val operationType: String,
    val 操作内容: String,
    val IP: String,
    val 操作时间: String
)
