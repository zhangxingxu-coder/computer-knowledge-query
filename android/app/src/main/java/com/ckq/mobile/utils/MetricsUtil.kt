package com.ckq.mobile.utils

import javax.inject.Inject
import javax.inject.Singleton

/**
 * 监控指标（NFR-05.4）
 * 自定义指标：冷启动时间、页面切换时间、接口响应时间、错误率。
 * 基于 Firebase Performance Monitoring（无 FCM 环境本地采集）。
 */
@Singleton
class MetricsUtil @Inject constructor() {

    private val metrics = mutableMapOf<String, Long>()

    /**
     * 记录接口响应时间。
     */
    fun recordApiLatency(api: String, durationMs: Long) {
        metrics["api.$api.latency"] = durationMs
    }

    /**
     * 记录页面切换时间。
     */
    fun recordPageTransition(page: String, durationMs: Long) {
        metrics["page.$page.transition"] = durationMs
    }

    /**
     * 记录冷启动时间。
     */
    fun recordColdStart(durationMs: Long) {
        metrics["coldStart"] = durationMs
    }

    /**
     * 记录错误率。
     */
    fun recordError(module: String, error: String) {
        val key = "error.$module"
        metrics[key] = (metrics[key] ?: 0) + 1
    }

    /**
     * 获取所有指标快照。
     */
    fun snapshot(): Map<String, Long> = metrics.toMap()
}
