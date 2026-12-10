package com.ckq.mobile.data.service

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 重试拦截器（AND-T-005）
 * 仅对幂等 GET 请求指数退避重试 1s/2s/4s，最多 3 次（NFR-02.2）。
 * 写操作（POST/PUT/PATCH/DELETE）不重试。
 */
@Singleton
class RetryHandler @Inject constructor() : Interceptor {

    companion object {
        private val BACKOFF_DELAYS_MS = longArrayOf(1000L, 2000L, 4000L)
        private const val MAX_RETRIES = 3
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isIdempotentGet = request.method == "GET"
        if (!isIdempotentGet) {
            return chain.proceed(request)
        }

        var lastException: IOException? = null
        var attempt = 0
        while (attempt <= MAX_RETRIES) {
            try {
                val response = chain.proceed(request)
                if (response.isSuccessful || response.code !in retryableCodes) {
                    return response
                }
                response.close()
            } catch (e: SocketTimeoutException) {
                lastException = e
            } catch (e: IOException) {
                lastException = e
            }
            attempt++
            if (attempt <= MAX_RETRIES) {
                val delay = BACKOFF_DELAYS_MS.getOrNull(attempt - 1) ?: 4000L
                try {
                    Thread.sleep(delay)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw lastException ?: IOException("重试被中断")
                }
            }
        }
        throw lastException ?: IOException("请求失败，已重试 $MAX_RETRIES 次")
    }

    private val retryableCodes = setOf(408, 429, 500, 502, 503, 504)
}
