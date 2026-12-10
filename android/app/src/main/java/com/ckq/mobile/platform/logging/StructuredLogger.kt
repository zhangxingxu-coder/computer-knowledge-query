package com.ckq.mobile.platform.logging

import com.ckq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 结构化日志平台层封装（AND-T-045 / NFR-05.3）
 * 含 requestId、时间、模块、级别、用户标识。
 * 基于 Logcat 结构化日志。
 */
@Singleton
class StructuredLogger @Inject constructor() {

    fun info(module: String, message: String, userId: String? = null) =
        Logger.info(module, message, userId)

    fun warn(module: String, message: String, userId: String? = null) =
        Logger.warn(module, message, userId)

    fun error(module: String, message: String, throwable: Throwable? = null, userId: String? = null) =
        Logger.error(module, message, throwable, userId)

    fun debug(module: String, message: String, userId: String? = null) =
        Logger.debug(module, message, userId)
}
