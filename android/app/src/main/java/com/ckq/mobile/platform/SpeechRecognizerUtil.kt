package com.ckq.mobile.platform

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 语音识别封装（AND-T-010 / 平台层）
 * 基于 SpeechRecognizer API 实现语音转文本。
 * 满足 MFR-04.1 语音输入搜索。
 */
@Singleton
class SpeechRecognizerUtil @Inject constructor(
    private val context: Context
) {

    sealed class SpeechResult {
        data class Success(val text: String) : SpeechResult()
        data class Error(val message: String) : SpeechResult()
    }

    /**
     * 构建语音识别 Intent。
     */
    fun buildRecognizerIntent(): Intent {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "请说出搜索关键词")
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        return intent
    }

    /**
     * 检测设备是否支持语音识别。
     */
    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    /**
     * 从语音识别结果 Intent 中提取文本。
     */
    fun extractText(data: Intent?): SpeechResult {
        val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        return if (results != null && results.isNotEmpty()) {
            SpeechResult.Success(results[0])
        } else {
            SpeechResult.Error("未识别到语音内容")
        }
    }
}
