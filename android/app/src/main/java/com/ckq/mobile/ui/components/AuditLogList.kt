package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.AuditLog

/**
 * 审计日志列表（AND-T-026）
 * 操作审计记录（NFR-03.4）。只追加不可删改。
 */
@Composable
fun AuditLogList(
    logs: List<AuditLog>,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(logs, key = { it.记录标识 }) { log ->
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = log.操作内容,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "操作人: ${log.操作人} | 类型: ${log.operationType} | 时间: ${log.操作时间}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
