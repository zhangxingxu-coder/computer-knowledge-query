package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.model.KnowledgePointCreateDTO
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.platform.ScreenshotGuardUtil
import com.ckq.mobile.ui.components.ContentAdminForm
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.ScreenshotGuard
import com.ckq.mobile.viewmodel.ContentAdminViewModel

/**
 * 知识点录入/编辑页（AND-T-040）
 * 知识点录入/编辑（富文本编辑器 MFR-06.1、触屏适配 MFR-06.3、字段校验 FR-06.4）。
 * 满足 FR-06.1/2/4、MFR-06.1/06.3/06.4。
 */
@Composable
fun KnowledgePointEditPage(
    routerUtil: RouterUtil,
    knowledgePointId: String,
    viewModel: ContentAdminViewModel = hiltViewModel(),
    screenshotGuardUtil: ScreenshotGuardUtil,
    modifier: Modifier = Modifier
) {
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)
    val validationErrors by viewModel.validationErrors.collectAsState(emptyMap())

    ScreenshotGuard(screenshotGuardUtil = screenshotGuardUtil, enabled = true) {
        Scaffold(
            topBar = { TopAppBar(title = { Text(text = "知识点录入") }) }
        ) { padding ->
            if (error != null) {
                EmptyState(message = error ?: "操作失败", modifier = Modifier.padding(padding))
            } else {
                ContentAdminForm(
                    initialData = null,
                    onSave = { dto ->
                        if (viewModel.validateKnowledgePoint(dto)) {
                            if (knowledgePointId.isNotEmpty()) {
                                viewModel.updateKnowledgePoint(
                                    knowledgePointId,
                                    com.ckq.mobile.model.KnowledgePointUpdateDTO(
                                        title = dto.title,
                                        domainId = dto.domainId,
                                        courseId = dto.courseId,
                                        topicId = dto.topicId,
                                        content = dto.content,
                                        conceptTags = dto.conceptTags,
                                        relatedKnowledgePointIds = dto.relatedKnowledgePointIds,
                                        status = dto.status
                                    )
                                )
                            } else {
                                viewModel.createKnowledgePoint(dto)
                            }
                        }
                    },
                    modifier = Modifier.padding(padding).fillMaxSize()
                )
            }
        }
    }
}
