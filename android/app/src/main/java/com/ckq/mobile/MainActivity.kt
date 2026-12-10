package com.ckq.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.ckq.mobile.navigation.NavGraph
import com.ckq.mobile.platform.BiometricAuthUtil
import com.ckq.mobile.ui.components.AuthInterceptor
import com.ckq.mobile.platform.ImagePickerUtil
import com.ckq.mobile.platform.ScreenshotGuardUtil
import com.ckq.mobile.platform.ThemeUtil
import com.ckq.mobile.platform.ThemeUtil.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 应用入口 Activity，生命周期管理 + Navigation Compose 路由宿主。
 * 满足 NFR-01.3 页面切换 ≤1s 的路由基础。
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var themeUtil: ThemeUtil

    @Inject
    lateinit var biometricAuthUtil: BiometricAuthUtil

    @Inject
    lateinit var screenshotGuardUtil: ScreenshotGuardUtil

    @Inject
    lateinit var imagePickerUtil: ImagePickerUtil

    @Inject
    lateinit var authInterceptor: AuthInterceptor

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by themeUtil.themeMode().collectAsState(ThemeUtil.ThemeMode.SYSTEM)
            CKQTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(
                        biometricAuthUtil = biometricAuthUtil,
                        screenshotGuardUtil = screenshotGuardUtil,
                        imagePickerUtil = imagePickerUtil,
                        authInterceptor = authInterceptor
                    )
                }
            }
        }
    }
}
