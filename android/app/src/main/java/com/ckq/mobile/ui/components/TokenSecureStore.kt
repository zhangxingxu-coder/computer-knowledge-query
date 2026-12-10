package com.ckq.mobile.ui.components

import android.content.Context
import com.ckq.mobile.platform.CryptoUtil
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Token 安全存储（AND-T-008 / 组件层，对应 design.md §10.2）
 * 基于 Android Keystore 加密存储 Token，禁止明文存储于普通文件或偏好文件。
 * 满足 MFR-05.2 Token 安全存储、NFR-03.3 安全存储、CO-M10 合规约束。
 */
@Singleton
class TokenSecureStore @Inject constructor(
    private val cryptoUtil: CryptoUtil,
    private val context: Context
) {

    private val secureDir: java.io.File =
        context.getDir("secure", Context.MODE_PRIVATE)

    private val tokenFile: java.io.File =
        java.io.File(secureDir, "token.enc")

    /**
     * 加密写入 Token。
     */
    fun saveToken(token: String) {
        val encrypted = cryptoUtil.encrypt(token)
        tokenFile.writeBytes(encrypted)
    }

    /**
     * 解密读取 Token，无 Token 返回 null。
     */
    fun getToken(): String? {
        if (!tokenFile.exists()) return null
        return try {
            val encrypted = tokenFile.readBytes()
            cryptoUtil.decrypt(encrypted)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * 删除 Token 与密钥。
     */
    fun clearToken() {
        if (tokenFile.exists()) tokenFile.delete()
        cryptoUtil.deleteKey()
    }
}
