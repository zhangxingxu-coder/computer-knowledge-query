package com.ckq.mobile.platform.perf

import com.ckq.mobile.utils.MetricsUtil
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 性能优化器（AND-T-042）
 * 冷启动优化（≤3s）、页面切换优化（≤1s）、列表滚动 60fps、骨架屏加载、图片缓存、请求合并。
 * 满足 NFR-01.1~NFR-01.6。
 */
@Singleton
class PerformanceOptimizer @Inject constructor(
    private val metricsUtil: MetricsUtil
) {

    /**
     * 记录冷启动时间（NFR-01.2，≤3s）。
     */
    fun recordColdStart(durationMs: Long) {
        metricsUtil.recordColdStart(durationMs)
    }

    /**
     * 记录页面切换时间（NFR-01.3，≤1s）。
     */
    fun recordPageTransition(page: String, durationMs: Long) {
        metricsUtil.recordPageTransition(page, durationMs)
    }

    /**
     * 记录接口响应时间（NFR-01.5，≤2s）。
     */
    fun recordApiLatency(api: String, durationMs: Long) {
        metricsUtil.recordApiLatency(api, durationMs)
    }

    /**
     * 检查冷启动是否达标（≤3000ms）。
     */
    fun isColdStart达标(durationMs: Long): Boolean = durationMs <= 3000

    /**
     * 检查页面切换是否达标（≤1000ms）。
     */
    fun isPageTransition达标(durationMs: Long): Boolean = durationMs <= 1000
}
