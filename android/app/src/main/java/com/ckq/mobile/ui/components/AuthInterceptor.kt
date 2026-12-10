package com.ckq.mobile.ui.components

import android.os.Handler
import android.os.Looper
import com.ckq.mobile.data.service.TokenManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 权限拦截器（AND-T-025 / 组件层，对应 design.md §10.2）
 * 网络层 401 拦截 + 权限校验（MFR-05.3 会话超时自动登出）。
 * 401 响应时清除本地 Token 与会话状态，通知跳转登录页。
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) {

    /**
     * 401 响应处理：清除 Token，触发会话过期回调（更新会话状态 + 跳转登录页）。
     * MFR-05.3：自动清除本地 Token 与会话状态，并跳转至登录页。
     */
    var onSessionExpired: (() -> Unit)? = null

    fun onUnauthorized() {
        tokenManager.clearToken()
        // 401 拦截器在 OkHttp 后台线程执行，回调须投递到主线程
        // 否则 navController.navigate() 和 Compose 状态更新会在非主线程触发（MFR-05.3）
        Handler(Looper.getMainLooper()).post {
            onSessionExpired?.invoke()
        }
    }

    /**
     * 检查当前是否已登录。
     */
    fun isLoggedIn(): Boolean = tokenManager.hasToken()
}
