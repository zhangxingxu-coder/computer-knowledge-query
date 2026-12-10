package com.ckq.mobile.platform

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * 生物识别封装（AND-T-009 / 平台层）
 * 基于 BiometricPrompt 实现指纹/面容识别。
 * 满足 MFR-05.1 生物识别登录、NFR-03.4 生物识别。
 * 不支持时降级为账号密码登录（R-M06）。
 */
@Singleton
class BiometricAuthUtil @Inject constructor(
    private val context: Context
) {

    sealed class BiometricResult {
        object Success : BiometricResult()
        data class Failed(val message: String) : BiometricResult()
        object NotSupported : BiometricResult()
    }

    /**
     * 检测生物识别可用性。
     */
    fun isAvailable(): Boolean {
        val biometricManager = BiometricManager.from(context)
        return biometricManager.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS
    }

    /**
     * 发起生物识别校验，挂起等待结果。
     * 必须在 UI 线程上下文中调用（需要 FragmentActivity）。
     */
    suspend fun authenticate(activity: FragmentActivity): BiometricResult {
        if (!isAvailable()) return BiometricResult.NotSupported
        return suspendCoroutine { continuation ->
            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("生物识别登录")
                .setSubtitle("请验证指纹或面容以登录")
                .setNegativeButtonText("取消")
                .build()
            val prompt = BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(context),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        continuation.resume(BiometricResult.Success)
                    }
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON || errorCode == BiometricPrompt.ERROR_USER_CANCELED) {
                            continuation.resume(BiometricResult.Failed("已取消"))
                        } else {
                            continuation.resume(BiometricResult.Failed(errString.toString()))
                        }
                    }
                    override fun onAuthenticationFailed() {
                        continuation.resume(BiometricResult.Failed("验证失败，请重试"))
                    }
                }
            )
            prompt.authenticate(promptInfo)
        }
    }
}
