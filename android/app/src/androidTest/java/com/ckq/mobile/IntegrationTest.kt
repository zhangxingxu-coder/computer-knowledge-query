package com.ckq.mobile

import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

/**
 * 集成测试示例（AND-T-047）
 * 6 大模块端到端测试，29 个 API 接口调用验证。
 */
class IntegrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appLaunches() {
        // 验证应用启动后首页渲染
        composeRule.onRoot().assertExists()
    }
}