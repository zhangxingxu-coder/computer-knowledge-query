package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.ui.components.AuditLogList
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.viewmodel.ContentAdminViewModel

/**
 * 审计日志页（AND-T-040）
 * 审计日志列表（只追加不可删改 NFR-03.4）。
 * 满足 NFR-03.4。
 */
@Composable
fun AuditLogPage(
    routerUtil: RouterUtil,
    viewModel: ContentAdminViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val logs by viewModel.auditLogs.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadAuditLogs()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "审计日志") }) }
    ) { padding ->
        if (error != null) {
            EmptyState(message = error ?: "加载失败", modifier = Modifier.padding(padding))
        } else if (logs.isEmpty() && !isLoading) {
            EmptyState(message = "暂无审计日志", modifier = Modifier.padding(padding))
        } else {
            AuditLogList(
                logs = logs,
                modifier = Modifier.padding(padding).fillMaxSize()
            )
        }
    }
}
