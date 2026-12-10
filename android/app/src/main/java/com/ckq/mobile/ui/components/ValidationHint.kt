package com.ckq.mobile.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 字段校验提示（AND-T-026）
 * 缺失字段提示（FR-06.4）。
 */
@Composable
fun ValidationHint(
    message: String?,
    modifier: Modifier = Modifier
) {
    if (message != null) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = modifier
        )
    }
}
