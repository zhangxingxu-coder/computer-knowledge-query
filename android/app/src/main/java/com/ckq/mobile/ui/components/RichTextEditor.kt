package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ckq.mobile.utils.HtmlUtil

/**
 * 富文本编辑器（AND-T-026）
 * 触屏适配富文本编辑器，加粗/斜体/列表/标题/链接，输出结构化 HTML（MFR-06.1）。
 * 简化实现：基于文本输入 + 格式工具栏，输出 HTML。
 */
@Composable
fun RichTextEditor(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var rawText by remember { mutableStateOf(HtmlUtil.stripHtml(value)) }

    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 格式工具栏
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
        ) {
            FormatButton("B") { rawText = wrap(rawText, "<strong>", "</strong>") }
            FormatButton("I") { rawText = wrap(rawText, "<em>", "</em>") }
            FormatButton("H1") { rawText = wrap(rawText, "<h1>", "</h1>") }
            FormatButton("•") { rawText = wrap(rawText, "<li>", "</li>") }
            FormatButton("🔗") { rawText = wrap(rawText, "<a href=\"#\">", "</a>") }
        }
        OutlinedTextField(
            value = rawText,
            onValueChange = { rawText = it; onValueChange(HtmlUtil.escapeHtml(it)) },
            label = { Text(text = "正文内容") },
            modifier = Modifier.fillMaxWidth().weight(1f),
            minLines = 8
        )
    }
}

@Composable
private fun FormatButton(label: String, onClick: () -> Unit) {
    androidx.compose.material3.OutlinedButton(onClick = onClick) {
        Text(text = label)
    }
}

private fun wrap(text: String, open: String, close: String): String = "$open$text$close"
