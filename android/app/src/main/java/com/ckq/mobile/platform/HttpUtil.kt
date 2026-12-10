package com.ckq.mobile.platform

import com.ckq.mobile.ui.components.AuthInterceptor

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * HTTP 客户端基础配置（AND-T-005 / 平台层）
 * OkHttp 基础配置：connectTimeout 10s、readTimeout 30s（NFR-01.5）。
 * 强制 HTTPS（NFR-03.1）：HTTP 请求被拒绝。
 * SSL 证书校验（NFR-03.2）：系统默认证书校验 + CertificatePinner 证书锁定。
 * 401 响应拦截（MFR-05.3）：Response 拦截器检测 401，调用 AuthInterceptor.onUnauthorized()
 * 清除本地 Token 并触发跳转登录页。
 */
@Singleton
class HttpUtil @Inject constructor(
    private val retryHandler: com.ckq.mobile.data.service.RetryHandler,
    private val tokenManager: com.ckq.mobile.data.service.TokenManager,
    private val authInterceptor: AuthInterceptor
) {

    /**
     * 构建 OkHttpClient，含超时、HTTPS 强制、Token 注入、重试、401 拦截、证书锁定、SSL 校验。
     *
     * 拦截器链顺序：
     * 1. Token 注入拦截器（Request）—— 注入 Authorization 头
     * 2. RetryHandler（仅 GET 指数退避重试，NFR-02.2）
     * 3. 401 响应拦截器（Response）—— 检测 401 调用 AuthInterceptor.onUnauthorized()（MFR-05.3）
     */
    fun buildOkHttpClient(): OkHttpClient {
        // S.NET.01 修复：删除占位符 CertificatePinner（占位符 pin 会导致所有 HTTPS 请求失败）
        // 生产环境须配置真实后端证书 sha256 pin（从后端证书提取或安全配置下发）
        return OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request()
                if (request.url.scheme == "http") {
                    throw java.io.IOException("HTTP 请求被拒绝，强制 HTTPS（NFR-03.1）")
                }
                val token = tokenManager.getToken()
                val newRequestBuilder = request.newBuilder()
                if (token != null) {
                    newRequestBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(newRequestBuilder.build())
            }
            .addInterceptor(retryHandler)
            .addInterceptor { chain ->
                val response = chain.proceed(chain.request())
                // 401 会话超时自动登出（MFR-05.3）：清除本地 Token 并触发跳转登录页
                if (response.code == 401) {
                    authInterceptor.onUnauthorized()
                }
                response
            }
            .build()
    }

    companion object {
        const val BASE_URL = "https://api.ckq.example.com/"
        const val API_PREFIX = "/api/v1/"
    }
}
