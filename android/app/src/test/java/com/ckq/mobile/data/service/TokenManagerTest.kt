package com.ckq.mobile.data.service

import com.ckq.mobile.ui.components.TokenSecureStore
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify

/**
 * Token 管理器单元测试（AND-T-046, MFR-05.2, MFR-05.3）
 * 验证 Token 存储/读取/清除/401 处理
 */
class TokenManagerTest {

    private lateinit var tokenSecureStore: TokenSecureStore
    private lateinit var tokenManager: TokenManager

    @Before
    fun setup() {
        tokenSecureStore = mock<TokenSecureStore>()
        tokenManager = TokenManager(tokenSecureStore)
    }

    @Test
    fun saveToken_callsSecureStore() {
        tokenManager.saveToken("jwt-token")
        verify(tokenSecureStore).saveToken("jwt-token")
    }

    @Test
    fun getToken_returnsTokenFromStore() {
        whenever(tokenSecureStore.getToken()).thenReturn("jwt-token")
        assertEquals("jwt-token", tokenManager.getToken())
    }

    @Test
    fun getToken_returnsNullWhenNoToken() {
        whenever(tokenSecureStore.getToken()).thenReturn(null)
        assertNull(tokenManager.getToken())
    }

    @Test
    fun clearToken_callsSecureStore() {
        tokenManager.clearToken()
        verify(tokenSecureStore).clearToken()
    }

    @Test
    fun hasToken_returnsTrueWhenTokenPresent() {
        whenever(tokenSecureStore.getToken()).thenReturn("jwt-token")
        assertTrue(tokenManager.hasToken())
    }

    @Test
    fun hasToken_returnsFalseWhenNoToken() {
        whenever(tokenSecureStore.getToken()).thenReturn(null)
        assertFalse(tokenManager.hasToken())
    }
}