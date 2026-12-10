package com.ckq.mobile.utils

import android.util.Log
import java.util.concurrent.atomic.AtomicLong

/**
 * 结构化日志（NFR-05.3）
 * 含 requestId、时间、模块、级别、用户标识。
 * 基于 Android Logcat。
 */
object Logger {

    private val sequence = AtomicLong(0)

    private fun format(level: String, module: String, message: String, userId: String? = null): String {
        val requestId = sequence.incrementAndGet()
        val ts = System.currentTimeMillis()
        val uid = userId?.let { " uid=$it" } ?: ""
        return "[req=$requestId ts=$ts level=$level module=$module$uid] $message"
    }

    fun info(module: String, message: String, userId: String? = null) =
        Log.i(module, format("INFO", module, message, userId))

    fun warn(module: String, message: String, userId: String? = null) =
        Log.w(module, format("WARN", module, message, userId))

    fun error(module: String, message: String, throwable: Throwable? = null, userId: String? = null) =
        Log.e(module, format("ERROR", module, message, userId), throwable)

    fun debug(module: String, message: String, userId: String? = null) =
        Log.d(module, format("DEBUG", module, message, userId))
}
