package com.ckq.mobile.utils

/**
 * HTML 处理工具（FR-03.3/FR-04.5）
 * 安全 HTML 净化：过滤脚本、事件处理器等 XSS 向量。
 * 关键词高亮：将关键词包裹为 <mark> 标签。
 */
object HtmlUtil {

    /**
     * 安全净化 HTML：移除 <script>、事件属性、javascript: 协议。
     */
    fun sanitize(html: String): String {
        var result = html
        // 移除 script 标签及其内容
        result = result.replace(Regex("(?i)<script[^>]*>.*?</script>", RegexOption.DOT_MATCHES_ALL), "")
        // 移除事件处理器属性
        result = result.replace(Regex("(?i)on\\w+\\s*=\\s*\"[^\"]*\""), "")
        result = result.replace(Regex("(?i)on\\w+\\s*=\\s*'[^']*'"), "")
        result = result.replace(Regex("""(?i)on\w+\s*=\s*[^\s>]*"""), "")
        // 移除 javascript: 协议
        result = result.replace(Regex("(?i)javascript:", RegexOption.IGNORE_CASE), "")
        return result
    }

    /**
     * 在正文中高亮关键词（转义后包裹 <mark>）。
     */
    fun highlight(text: String, keyword: String?): String {
        if (keyword.isNullOrBlank()) return text
        val escapedKeyword = Regex.escape(keyword)
        return text.replace(
            Regex("($escapedKeyword)"),
            "<mark>$1</mark>"
        )
    }

    /**
     * 纯文本转义 HTML 特殊字符。
     */
    fun escapeHtml(text: String): String =
        text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")

    /**
     * 去除 HTML 标签（简化实现）。
     */
    fun stripHtml(html: String): String =
        html.replace(Regex("<[^>]*>"), "")
}
