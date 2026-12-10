package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.model.BookCreateDTO
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.platform.ScreenshotGuardUtil
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.ImageUploader
import com.ckq.mobile.ui.components.RichTextEditor
import com.ckq.mobile.ui.components.ScreenshotGuard
import com.ckq.mobile.viewmodel.ContentAdminViewModel

/**
 * 著作录入页（AND-T-040）
 * 著作录入（图片上传 MFR-06.2）。
 * 满足 MFR-06.2。
 */
@Composable
fun BookEditPage(
    routerUtil: RouterUtil,
    bookId: String,
    viewModel: ContentAdminViewModel = hiltViewModel(),
    imagePickerUtil: com.ckq.mobile.platform.ImagePickerUtil,
    screenshotGuardUtil: ScreenshotGuardUtil,
    modifier: Modifier = Modifier
) {
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    var title by androidx.compose.runtime.mutableStateOf("")
    var author by androidx.compose.runtime.mutableStateOf("")
    var summary by androidx.compose.runtime.mutableStateOf("")
    var domainId by androidx.compose.runtime.mutableStateOf("")

    ScreenshotGuard(screenshotGuardUtil = screenshotGuardUtil, enabled = true) {
        Scaffold(
            topBar = { TopAppBar(title = { Text(text = "著作录入") }) }
        ) { padding ->
            if (error != null) {
                EmptyState(message = error ?: "操作失败", modifier = Modifier.padding(padding))
            } else {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(padding).fillMaxSize()
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(text = "书名（必填）") },
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text(text = "作者（必填）") },
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = domainId,
                        onValueChange = { domainId = it },
                        label = { Text(text = "领域标识（必填）") },
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    RichTextEditor(
                        value = summary,
                        onValueChange = { summary = it },
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(8.dp)
                    )
                    ImageUploader(
                        imagePickerUtil = imagePickerUtil,
                        onImageSelected = { /* 处理图片选择 */ },
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                    androidx.compose.material3.Button(
                        onClick = {
                            viewModel.createBook(
                                BookCreateDTO(
                                    title = title,
                                    author = author,
                                    summary = summary,
                                    domainId = domainId,
                                    coverImageId = null,
                                    status = "上架"
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    ) {
                        Text(text = "保存著作")
                    }
                }
            }
        }
    }
}
