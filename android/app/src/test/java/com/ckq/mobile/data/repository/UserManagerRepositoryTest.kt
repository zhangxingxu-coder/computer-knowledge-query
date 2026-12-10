package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.StatusUpdateRequest
import com.ckq.mobile.model.CreateUserRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import kotlin.test.assertFailsWith
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any

/**
 * 用户管理 Repository 单元测试（AND-T-046）
 * 验证用户列表、创建用户、启用/禁用（API-27~29, FR-05.2）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UserManagerRepositoryTest {

    private val apiClient: ApiClient = mock<ApiClient>()
    private val errorHandler: ErrorHandler = mock<ErrorHandler>()
    private val repository = UserManagerRepository(apiClient, errorHandler)

    @Test
    fun getUsers_returnsList() = runTest {
        val users = listOf(com.ckq.mobile.model.UserDTO("u1", "admin", "admin", "active", "2026-01-01"))
        whenever(apiClient.api.getUsers()).thenReturn(users)

        val result = repository.getUsers()
        assertEquals(1, result.size)
        assertEquals("admin", result[0].账号)
    }

    @Test
    fun getUsers_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.AuthorizationException("无权限访问")
        whenever(apiClient.api.getUsers()).thenThrow(RuntimeError("无权限"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.AuthorizationException> {
            repository.getUsers()
        }
    }

    @Test
    fun createUser_returnsIdResponse() = runTest {
        whenever(apiClient.api.createUser(CreateUserRequest("newuser", "password123", "learner"))).thenReturn(com.ckq.mobile.model.IdResponse("u2"))

        val result = repository.createUser("newuser", "password123", "learner")
        assertEquals("u2", result.标识)
    }

    @Test
    fun createUser_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.ValidationException("字段校验错误")
        whenever(apiClient.api.createUser(CreateUserRequest("newuser", "password123", "learner"))).thenThrow(RuntimeError("校验失败"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.ValidationException> {
            repository.createUser("newuser", "password123", "learner")
        }
    }

    @Test
    fun updateUserStatus_sendsStatusRequest() = runTest {
        whenever(apiClient.api.updateUserStatus("u1", StatusUpdateRequest("禁用"))).thenReturn(com.ckq.mobile.model.SuccessResponse(true))

        val result = repository.updateUserStatus("u1", "禁用")
        assertTrue(result.success)
    }

    @Test
    fun updateUserStatus_failure_throwsMappedError() = runTest {
        val error = ErrorHandler.AppException.AuthorizationException("无权限访问")
        whenever(apiClient.api.updateUserStatus("u1", StatusUpdateRequest("禁用"))).thenThrow(RuntimeError("无权限"))
        whenever(errorHandler.fromNetworkError(any())).thenReturn(error)

        assertFailsWith<ErrorHandler.AppException.AuthorizationException> {
            repository.updateUserStatus("u1", "禁用")
        }
    }
}