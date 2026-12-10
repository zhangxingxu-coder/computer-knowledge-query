package com.ckq.mobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import com.ckq.mobile.platform.BiometricAuthUtil
import kotlinx.coroutines.launch

/**
 * 生物识别认证器（AND-T-025）
 * 调用 BiometricAuthUtil，校验通过触发登录（MFR-05.1）。
 *
 * S.AUTH.02 修复：点击触发 biometricAuthUtil.authenticate(activity)，
 * 认证成功后调用 onAuthenticated 回调执行实际登录逻辑。
 */
@Composable
fun BiometricAuthenticator(
    biometricAuthUtil: BiometricAuthUtil,
    onAuthenticated: () -> Unit,
    onNotSupported: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    // BiometricPrompt UI 由系统弹窗处理，此组件为状态展示与触发入口
    if (biometricAuthUtil.isAvailable()) {
        Text(
            text = "支持生物识别登录",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = modifier.clickable {
                // S.AUTH.02 修复：点击触发生物识别认证，成功后回调登录
                if (activity != null) {
                    scope.launch {
                        val result = biometricAuthUtil.authenticate(activity)
                        if (result is BiometricAuthUtil.BiometricResult.Success) {
                            onAuthenticated()
                        } else if (result is BiometricAuthUtil.BiometricResult.NotSupported) {
                            onNotSupported()
                        }
                    }
                }
            }
        )
    } else {
        Text(
            text = "设备不支持生物识别，请使用账号密码登录",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
    }
}
