package com.ckq.mobile.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.ckq.mobile.platform.ImagePickerUtil

/**
 * 图片上传器（AND-T-026）
 * 相册选择/拍照上传（MFR-06.2）。
 */
@Composable
fun ImageUploader(
    imagePickerUtil: ImagePickerUtil,
    onImageSelected: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualImage()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            onImageSelected(uri)
        }
    }

    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Button(
            onClick = { pickerLauncher.launch(null) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "从相册选择图片")
        }
        if (selectedUri != null) {
            Text(
                text = "已选择图片: $selectedUri",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
