package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 阅读进度指示器（AND-T-021）
 * 显示当前章节位置与总章节进度。
 */
@Composable
fun ProgressIndicator(
    currentChapter: Int,
    totalChapters: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxHeight(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$currentChapter / $totalChapters",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    if (totalChapters > 0) {
        LinearProgressIndicator(
            progress = currentChapter.toFloat() / totalChapters.toFloat(),
            modifier = Modifier.fillMaxWidth().height(4.dp)
        )
    }
}
