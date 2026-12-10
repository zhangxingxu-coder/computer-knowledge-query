package com.ckq.mobile.utils

import org.junit.Test
import org.junit.Assert.*

/**
 * HTML 处理工具单元测试（AND-T-046）
 */
class HtmlUtilTest {

    @Test
    fun sanitize_removesScriptTags() {
        val html = "<p>Hello</p><script>alert('xss')</script>"
        val result = HtmlUtil.sanitize(html)
        assertFalse(result.contains("script"))
        assertTrue(result.contains("Hello"))
    }

    @Test
    fun sanitize_removesEventHandlers() {
        val html = "<p onclick=\"alert(1)\">Hello</p>"
        val result = HtmlUtil.sanitize(html)
        assertFalse(result.contains("onclick"))
    }

    @Test
    fun highlight_wrapsKeyword() {
        val result = HtmlUtil.highlight("进程同步是指进程之间的协调", "进程")
        assertTrue(result.contains("<mark>进程</mark>"))
    }

    @Test
    fun highlight_noKeyword_returnsOriginal() {
        val text = "进程同步"
        val result = HtmlUtil.highlight(text, null)
        assertEquals(text, result)
    }

    @Test
    fun escapeHtml_escapesSpecialChars() {
        val result = HtmlUtil.escapeHtml("<p>&'")
        assertTrue(result.contains("&lt;"))
        assertTrue(result.contains("&amp;"))
    }
}