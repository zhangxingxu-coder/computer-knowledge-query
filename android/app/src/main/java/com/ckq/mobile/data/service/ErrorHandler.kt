package com.ckq.mobile.data.service

import com.ckq.mobile.utils.Logger

/**
 * 统一错误处理器（AND-T-005）
 * 映射 HTTP 状态码 → 异常类型与用户提示，对应 design.md §7.3.3 状态码表。
 *
 * S.API.01 修复：后端 message 不直接作为 userMessage 展示给用户，
 * 所有用户提示使用预定义通用消息；后端 message 仅记录日志用于调试（CWE-209 防护）。
 */
object ErrorHandler {

    sealed class AppException(
        val httpCode: Int,
        val userMessage: String
    ) : Exception(userMessage) {
        class ValidationException(message: String) : AppException(400, message)
        class AuthenticationException(message: String = "请先登录") : AppException(401, message)
        class AuthorizationException(message: String = "无权限访问") : AppException(403, message)
        class ResourceNotFoundException(message: String) : AppException(404, message)
        class RateLimitException(message: String = "请求过于频繁") : AppException(429, message)
        class ServerException(message: String = "系统繁忙，请稍后重试") : AppException(500, message)
        class NetworkException(message: String = "网络连接失败，请检查网络") : AppException(0, message)
        class UnknownException(message: String) : AppException(0, message)
    }

    /**
     * 根据 HTTP 状态码与后端 message 构造异常。
     * S.API.01 修复：bodyMessage 仅记录日志，不作为 userMessage；
     * 用户提示使用预定义通用消息，避免泄露后端内部信息。
     */
    fun fromHttpCode(httpCode: Int, bodyMessage: String? = null): AppException {
        // 后端 message 仅记录日志，不展示给用户（CWE-209 防护）
        if (bodyMessage != null && bodyMessage.isNotEmpty()) {
            Logger.error("ErrorHandler", "后端错误响应 [httpCode=$httpCode]: $bodyMessage")
        }
        return when (httpCode) {
            400 -> AppException.ValidationException("字段校验错误")
            401 -> AppException.AuthenticationException("请先登录")
            403 -> AppException.AuthorizationException("无权限访问")
            404 -> AppException.ResourceNotFoundException("资源不存在")
            429 -> AppException.RateLimitException("请求过于频繁")
            500, 502, 503 -> AppException.ServerException("系统繁忙，请稍后重试")
            else -> AppException.UnknownException("未知错误")
        }
    }

    /**
     * 网络异常（IO 错误等）。
     */
    fun fromNetworkError(thrown: Throwable): AppException =
        AppException.NetworkException(thrown.message ?: "网络连接失败，请检查网络")

    /**
     * 获取用户提示信息。
     */
    fun userMessage(exception: AppException): String = exception.userMessage
}
