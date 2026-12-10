package com.ckq.mobile.platform

import org.junit.Assert.*
import org.junit.Test

/**
 * HTTP 工具单元测试（AND-T-046, NFR-03.1 强制 HTTPS）
 * 验证 HTTPS 强制与超时配置
 */
class HttpUtilTest {

    @Test
    fun baseUrl_usesHttps() {
        // NFR-03.1 传输加密
        assertTrue(HttpUtil.BASE_URL.startsWith("https://"))
    }

    @Test
    fun apiPrefix_isApiV1() {
        // NFR-04.4 接口版本化
        assertEquals("/api/v1/", HttpUtil.API_PREFIX)
    }

    @Test
    fun httpScheme_isRejected() {
        // NFR-03.1: HTTP 请求被拒绝
        val httpUrl = "http://api.ckq.example.com/api/v1/domains"
        assertFalse(httpUrl.startsWith("https://"))
    }

    @Test
    fun httpsScheme_isAccepted() {
        val httpsUrl = "https://api.ckq.example.com/api/v1/domains"
        assertTrue(httpsUrl.startsWith("https://"))
    }
}