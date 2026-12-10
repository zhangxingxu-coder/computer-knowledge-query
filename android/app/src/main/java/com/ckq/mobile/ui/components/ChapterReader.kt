package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import com.ckq.mobile.utils.HtmlUtil

/**
 * 章节阅读器（AND-T-022）
 * 渲染章节正文 HTML（安全 HTML 渲染，过滤脚本防 XSS），字号档位驱动正文渲染（FR-03.3/6）。
 * 使用 AndroidView WebView 渲染净化后的 HTML。
 */
@Composable
fun ChapterReader(
    contentHtml: String,
    keyword: String?,
    fontSizeLevel: FontSizeLevel,
    modifier: Modifier = Modifier
) {
    val sanitized = HtmlUtil.sanitize(contentHtml)
    val highlighted = keyword?.let { HtmlUtil.highlight(sanitized, it) } ?: sanitized
    val fontSizePx = fontSizeLevelToSp(fontSizeLevel)

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = false
                settings.domStorageEnabled = false
                loadDataWithBaseURL(
                    null,
                    buildHtml(highlighted, fontSizePx),
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(
                null,
                buildHtml(highlighted, fontSizePx),
                "text/html",
                "UTF-8",
                null
            )
        },
        modifier = modifier.fillMaxSize()
    )
}

private fun buildHtml(body: String, fontSizePx: Int): String =
    """
        <!DOCTYPE html>
        <html>
        <head>
        <meta charset="UTF-8">
        <style>
          body { font-size: ${fontSizePx}px; line-height: 1.8; padding: 16px; }
          mark { background: #FEF7E0; color: #B06000; padding: 2px 0; }
        </style>
        </head>
        <body>
        $body
        </body>
        </html>
    """.trimIndent()
