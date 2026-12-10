package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.LoginRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import kotlin.test.assertFailsWith
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any
import org.mockito.kotlin.verify

/**
 * 认证 Repository 单元测试（AND-T-046）
 * 验证登录、登出、会话校验、401 自动登出（FR-05.1/4, MFR-05.1~05.3）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryTest {

    private val apiClient: ApiClient = mock<ApiClient>()
    private val tokenManager: com.ckq.mobile.data.service.TokenManager = mock<com.ckq.mobile.data.service.TokenManager>()
    private val errorHandler: ErrorHandler = mock<ErrorHandler>()
    private val repository = AuthRepository(apiClient, tokenManager, errorHandler)

    @Test
    fun login_success_savesToken() = runTest {
        val response = com.ckq.mobile.model.LoginResponse("jwt-token", "u1", "learner")
        whenever(apiClient.api.login(LoginRequest("admin", "123456"))).thenReturn(response)

        val result = repository.login("admin", "123456")
        assertEquals("jwt-token", result.token)
        assertEquals("u1", result.用户标识)
        assertEquals("learner", result.角色)
        verify(tokenManager).saveToken("jwt-token")
    }

    @Test
    fun login_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.AuthenticationException("账号或密码错误")
        whenever(apiClient.api.login(LoginRequest("admin", "wrong"))).thenThrow(RuntimeError("账号或密码错误"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.AuthenticationException> {
            repository.login("admin", "wrong")
        }
    }

    @Test
    fun logout_success_clearsToken() = runTest {
        whenever(apiClient.api.logout()).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        val result = repository.logout()
        assertTrue(result)
        verify(tokenManager).clearToken()
    }

    @Test
    fun logout_failure_clearsTokenAndReturnsFalse() = runTest {
        whenever(apiClient.api.logout()).thenThrow(RuntimeError("网络错误"))

        val result = repository.logout()
        assertFalse(result)
        // 即使失败也清除 Token
        verify(tokenManager).clearToken()
    }

    @Test
    fun getSession_returnsSession() = runTest {
        val session = com.ckq.mobile.model.SessionDTO("u1", "learner", "active")
        whenever(apiClient.api.getSession()).thenReturn(session)

        val result = repository.getSession()
        assertNotNull(result)
        assertEquals("learner", result!!.角色)
    }

    @Test
    fun getSession_failure_returnsNull() = runTest {
        whenever(apiClient.api.getSession()).thenThrow(RuntimeError("未登录"))

        val result = repository.getSession()
        assertNull(result)
    }

    @Test
    fun onUnauthorized_clearsToken() {
        repository.onUnauthorized()
        verify(tokenManager).clearToken()
    }

    @Test
    fun isLoggedIn_returnsTokenPresence() {
        whenever(tokenManager.hasToken()).thenReturn(true)
        assertTrue(repository.isLoggedIn())

        whenever(tokenManager.hasToken()).thenReturn(false)
        assertFalse(repository.isLoggedIn())
    }
}