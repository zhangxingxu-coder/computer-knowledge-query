package com.ckq.mobile.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.ckq.mobile.utils.HtmlUtil

/**
 * 高亮文本渲染器（AND-T-018）
 * 接收正文文本与关键词，使用 AnnotatedString 高亮关键词（FR-04.5）。
 * 安全转义，防止 XSS。
 */
@Composable
fun HighlightText(
    text: String,
    keyword: String?,
    modifier: Modifier = Modifier
) {
    val annotated = buildAnnotatedString {
        if (keyword.isNullOrBlank()) {
            append(HtmlUtil.escapeHtml(text))
        } else {
            val escapedText = HtmlUtil.escapeHtml(text)
            val escapedKeyword = HtmlUtil.escapeHtml(keyword)
            val index = escapedText.indexOf(escapedKeyword)
            if (index == -1) {
                append(escapedText)
            } else {
                if (index > 0) append(escapedText.substring(0, index))
                withStyle(
                    style = SpanStyle(
                        background = MaterialTheme.colorScheme.tertiary,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    append(escapedKeyword)
                }
                if (index + escapedKeyword.length < escapedText.length) {
                    append(escapedText.substring(index + escapedKeyword.length))
                }
            }
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}

/**
 * 构建带高亮的 AnnotatedString（非 Composable 版本，供复用）。
 */
fun buildHighlightedAnnotatedString(
    text: String,
    keyword: String?
): AnnotatedString {
    return buildAnnotatedString {
        if (keyword.isNullOrBlank()) {
            append(text)
        } else {
            val index = text.indexOf(keyword)
            if (index == -1) {
                append(text)
            } else {
                if (index > 0) append(text.substring(0, index))
                withStyle(
                    style = SpanStyle(
                        background = androidx.compose.ui.graphics.Color(0xFFFEF7E0)
                    )
                ) {
                    append(keyword)
                }
                if (index + keyword.length < text.length) {
                    append(text.substring(index + keyword.length))
                }
            }
        }
    }
}
