package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.CreateUserRequest
import com.ckq.mobile.model.IdResponse
import com.ckq.mobile.model.StatusUpdateRequest
import com.ckq.mobile.model.SuccessResponse
import com.ckq.mobile.model.UserDTO
import com.ckq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户管理 Repository（AND-T-039）
 * 封装 API 调用（GET /api/v1/admin/users、POST /admin/users、PATCH /admin/users/{id}/status）。
 * 满足 FR-05.2、API-27/28/29。
 */
@Singleton
class UserManagerRepository @Inject constructor(
    private val apiClient: ApiClient,
    private val errorHandler: ErrorHandler
) {

    /**
     * 获取用户列表（API-27）。
     */
    suspend fun getUsers(): List<UserDTO> {
        return try {
            apiClient.api.getUsers()
        } catch (e: Exception) {
            Logger.error("UserManagerRepository", "getUsers failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 创建用户（API-28）。
     */
    suspend fun createUser(username: String, password: String, role: String): IdResponse {
        return try {
            apiClient.api.createUser(CreateUserRequest(username, password, role))
        } catch (e: Exception) {
            Logger.error("UserManagerRepository", "createUser failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 用户启用/禁用（API-29）。
     */
    suspend fun updateUserStatus(userId: String, status: String): SuccessResponse {
        return try {
            apiClient.api.updateUserStatus(userId, StatusUpdateRequest(status))
        } catch (e: Exception) {
            Logger.error("UserManagerRepository", "updateUserStatus failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }
}
