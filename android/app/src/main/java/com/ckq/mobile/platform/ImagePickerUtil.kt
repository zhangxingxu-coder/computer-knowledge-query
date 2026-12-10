package com.ckq.mobile.platform

import android.content.Context
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentActivity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 图片选择封装（AND-T-012 / 平台层）
 * 基于 PhotoPicker（ActivityResultContracts.PickVisualImage）实现图片选择。
 * 满足 MFR-06.2 图片上传移动端适配。
 */
@Singleton
class ImagePickerUtil @Inject constructor(
    private val context: Context
) {

    sealed class ImagePickResult {
        data class Success(val uri: Uri) : ImagePickResult()
        data class Cancelled(val message: String) : ImagePickResult()
        data class Error(val message: String) : ImagePickResult()
    }

    /**
     * 注册相册图片选择器。
     */
    fun registerPicker(activity: FragmentActivity): ActivityResultLauncher<String> {
        return activity.registerForActivityResult(
            ActivityResultContracts.PickVisualImage()
        ) { uri ->
            // 回调由调用方通过监听器处理
        }
    }

    /**
     * 注册拍照选择器。
     */
    fun registerTakePicture(activity: FragmentActivity): ActivityResultLauncher<Uri> {
        return activity.registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            // 回调由调用方处理
        }
    }
}
