package com.ckq.mobile.ui.components

import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.ckq.mobile.platform.ScreenshotGuardUtil

/**
 * 截图保护视图（AND-T-026）
 * 禁止截屏/录屏（MFR-06.4 / NFR-03.9）。
 * 内容管理页启用 FLAG_SECURE。
 */
@Composable
fun ScreenshotGuard(
    screenshotGuardUtil: ScreenshotGuardUtil,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activity = (context as? android.app.Activity)

    DisposableEffect(enabled, activity) {
        if (enabled && activity != null) {
            screenshotGuardUtil.enable(activity)
        }
        onDispose {
            if (activity != null) {
                screenshotGuardUtil.disable(activity)
            }
        }
    }

    content()
}
