package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.data.service.TokenManager
import com.ckq.mobile.model.LoginRequest
import com.ckq.mobile.model.LoginResponse
import com.ckq.mobile.model.SessionDTO
import com.ckq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 认证 Repository（AND-T-039）
 * 封装 API 调用（POST /api/v1/auth/login、POST /auth/logout、GET /auth/session）。
 * 满足 FR-05.1/4、MFR-05.1/05.2/05.3。
 */
@Singleton
class AuthRepository @Inject constructor(
    private val apiClient: ApiClient,
    private val tokenManager: TokenManager,
    private val errorHandler: ErrorHandler
) {

    /**
     * 用户登录（API-17）。
     * 成功后 Token 写入 Keystore 安全存储（MFR-05.2）。
     */
    suspend fun login(username: String, password: String): LoginResponse {
        return try {
            val response = apiClient.api.login(LoginRequest(username, password))
            tokenManager.saveToken(response.token)
            response
        } catch (e: Exception) {
            Logger.error("AuthRepository", "login failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 用户退出（API-18）。
     */
    suspend fun logout(): Boolean {
        return try {
            apiClient.api.logout()
            tokenManager.clearToken()
            true
        } catch (e: Exception) {
            Logger.error("AuthRepository", "logout failed: ${e.message}")
            tokenManager.clearToken()
            false
        }
    }

    /**
     * 会话状态（API-19）。
     */
    suspend fun getSession(): SessionDTO? {
        return try {
            apiClient.api.getSession()
        } catch (e: Exception) {
            Logger.error("AuthRepository", "getSession failed: ${e.message}")
            null
        }
    }

    /**
     * 401 会话超时自动登出（MFR-05.3）。
     */
    fun onUnauthorized() {
        tokenManager.clearToken()
    }

    /**
     * 是否已登录。
     */
    fun isLoggedIn(): Boolean = tokenManager.hasToken()
}
