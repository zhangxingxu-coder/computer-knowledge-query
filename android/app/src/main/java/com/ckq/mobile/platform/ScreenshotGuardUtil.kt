package com.ckq.mobile.platform

import android.view.WindowManager
import android.app.Activity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 截图保护封装（AND-T-012 / 平台层）
 * 设置 WindowManager.LayoutParams.FLAG_SECURE 禁止截屏/录屏。
 * 满足 MFR-06.4 内容管理截图保护、NFR-03.9 截图敏感内容保护。
 */
@Singleton
class ScreenshotGuardUtil @Inject constructor() {

    /**
     * 启用截图保护（内容管理页）。
     */
    fun enable(activity: Activity) {
        activity.window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
    }

    /**
     * 禁用截图保护（离开内容管理页）。
     */
    fun disable(activity: Activity) {
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
}
