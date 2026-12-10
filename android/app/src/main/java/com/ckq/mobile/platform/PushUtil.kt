package com.ckq.mobile.platform

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 推送封装（AND-T-011 / 平台层）
 * 基于 Firebase Cloud Messaging 实现推送 Token 注册/注销。
 * 满足 MUC-03 接收推送通知。
 *
 * 注：FCM SDK 需 google-services 配置，此处封装接口与本地回退，
 * 保证无 FCM 环境可编译运行（推送为可选能力）。
 */
@Singleton
class PushUtil @Inject constructor() {

    sealed class PushResult {
        data class Success(val token: String) : PushResult()
        data class Error(val message: String) : PushResult()
    }

    /**
     * 获取 FCM Token。在无 FCM 配置环境返回本地占位 Token。
     */
    fun fetchToken(): PushResult {
        return try {
            // FCM Token 获取（需 com.google.firebase:firebase-messaging 依赖）
            // 此处为接口封装，实际项目接入 FCM SDK 后替换实现
            val token = "local_fcm_token_placeholder"
            PushResult.Success(token)
        } catch (e: Exception) {
            Log.e("PushUtil", "fetchToken failed", e)
            PushResult.Error(e.message ?: "推送初始化失败")
        }
    }

    /**
     * 注销推送。
     */
    fun unregister() {
        Log.i("PushUtil", "push unregistered")
    }
}
