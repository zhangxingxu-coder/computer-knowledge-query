package com.ckq.mobile.data.service

import org.junit.Test
import org.junit.Assert.*

/**
 * 错误处理器单元测试（AND-T-046）
 */
class ErrorHandlerTest {

    @Test
    fun fromHttpCode_401_returnsAuthenticationException() {
        val ex = ErrorHandler.fromHttpCode(401)
        assertTrue(ex is ErrorHandler.AppException.AuthenticationException)
        assertEquals("请先登录", ex.userMessage)
    }

    @Test
    fun fromHttpCode_404_returnsResourceNotFoundException() {
        val ex = ErrorHandler.fromHttpCode(404, "领域不存在")
        assertTrue(ex is ErrorHandler.AppException.ResourceNotFoundException)
        assertEquals("领域不存在", ex.userMessage)
    }

    @Test
    fun fromHttpCode_500_returnsServerException() {
        val ex = ErrorHandler.fromHttpCode(500)
        assertTrue(ex is ErrorHandler.AppException.ServerException)
    }

    @Test
    fun fromHttpCode_403_returnsAuthorizationException() {
        val ex = ErrorHandler.fromHttpCode(403)
        assertTrue(ex is ErrorHandler.AppException.AuthorizationException)
    }

    @Test
    fun fromNetworkError_returnsNetworkException() {
        val ex = ErrorHandler.fromNetworkError(java.io.IOException("timeout"))
        assertTrue(ex is ErrorHandler.AppException.NetworkException)
    }

    @Test
    fun userMessage_returnsCorrectMessage() {
        val ex = ErrorHandler.fromHttpCode(429)
        assertEquals("请求过于频繁", ErrorHandler.userMessage(ex))
    }
}