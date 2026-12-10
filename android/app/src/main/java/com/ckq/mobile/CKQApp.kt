package com.ckq.mobile

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * 应用入口 Application，启用 Hilt 依赖注入（NFR-05.1）。
 */
@HiltAndroidApp
class CKQApp : Application()
