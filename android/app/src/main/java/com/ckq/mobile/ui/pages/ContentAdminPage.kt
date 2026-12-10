package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.platform.ScreenshotGuardUtil
import com.ckq.mobile.ui.components.ScreenshotGuard

/**
 * 内容管理首页（AND-T-040）
 * 内容管理首页（知识点录入/编辑、著作录入、审计日志入口）。
 * 满足 FR-06.1/2/3/4、MFR-06.4 截图保护。
 */
@Composable
fun ContentAdminPage(
    routerUtil: RouterUtil,
    screenshotGuardUtil: ScreenshotGuardUtil,
    modifier: Modifier = Modifier
) {
    ScreenshotGuard(screenshotGuardUtil = screenshotGuardUtil, enabled = true) {
        Scaffold(
            topBar = { TopAppBar(title = { Text(text = "内容管理") }) }
        ) { padding ->
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(padding).fillMaxSize()
            ) {
                androidx.compose.material3.Button(
                    onClick = { routerUtil.navigateKnowledgePointEdit() },
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text(text = "知识点录入/编辑")
                }
                androidx.compose.material3.Button(
                    onClick = { routerUtil.navigateBookEdit() },
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text(text = "著作录入")
                }
                androidx.compose.material3.Button(
                    onClick = { routerUtil.navigateAuditLog() },
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text(text = "审计日志")
                }
            }
        }
    }
}
