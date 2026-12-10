package com.ckq.mobile.data.service

import com.ckq.mobile.ui.components.TokenSecureStore
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Token 管理器（AND-T-005）
 * Token 存储/刷新/过期处理。401 触发清除。
 * 满足 MFR-05.3 会话超时自动登出。
 */
@Singleton
class TokenManager @Inject constructor(
    private val tokenSecureStore: TokenSecureStore
) {

    /**
     * 获取当前 Token（Keystore 安全区读取）。
     */
    fun getToken(): String? = tokenSecureStore.getToken()

    /**
     * 保存 Token（Keystore 加密存储）。
     */
    fun saveToken(token: String) {
        tokenSecureStore.saveToken(token)
    }

    /**
     * 清除 Token（401 触发，MFR-05.3）。
     */
    fun clearToken() {
        tokenSecureStore.clearToken()
    }

    /**
     * Token 是否存在。
     */
    fun hasToken(): Boolean = getToken() != null
}
