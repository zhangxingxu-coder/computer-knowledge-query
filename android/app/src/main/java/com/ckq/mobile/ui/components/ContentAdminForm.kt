package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.KnowledgePointCreateDTO

/**
 * 内容管理表单（AND-T-026）
 * 触屏适配表单，控件 ≥44×44 dp（MFR-06.3）。
 * 知识点录入/编辑表单。
 */
@Composable
fun ContentAdminForm(
    initialData: KnowledgePointCreateDTO?,
    onSave: (KnowledgePointCreateDTO) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(initialData?.title ?: "") }
    var domainId by remember { mutableStateOf(initialData?.domainId ?: "") }
    var content by remember { mutableStateOf(initialData?.content ?: "") }
    var status by remember { mutableStateOf(initialData?.status ?: "上架") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var domainError by remember { mutableStateOf<String?>(null) }
    var contentError by remember { mutableStateOf<String?>(null) }

    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (initialData == null) "知识点录入" : "知识点编辑",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; titleError = null },
            label = { Text(text = "标题（必填）") },
            modifier = Modifier.fillMaxWidth(),
            isError = titleError != null
        )
        ValidationHint(message = titleError)
        OutlinedTextField(
            value = domainId,
            onValueChange = { domainId = it; domainError = null },
            label = { Text(text = "领域标识（必填）") },
            modifier = Modifier.fillMaxWidth(),
            isError = domainError != null
        )
        ValidationHint(message = domainError)
        RichTextEditor(
            value = content,
            onValueChange = { content = it },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        ValidationHint(message = contentError)
        StatusToggle(
            isOnShelf = status == "上架",
            onToggle = { status = if (it) "上架" else "下架" },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val valid = validate(title, domainId, content) { msg -> when {
                    it.contains("标题") -> titleError = msg
                    it.contains("领域") -> domainError = msg
                    it.contains("内容") -> contentError = msg
                } }
                if (valid) {
                    onSave(
                        KnowledgePointCreateDTO(
                            title = title,
                            domainId = domainId,
                            courseId = null,
                            topicId = null,
                            content = content,
                            conceptTags = emptyList(),
                            relatedKnowledgePointIds = emptyList(),
                            status = status
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "保存")
        }
    }
}

private fun validate(
    title: String,
    domainId: String,
    content: String,
    onError: (String) -> Unit
): Boolean {
    var valid = true
    if (title.isBlank()) {
        onError("标题为必填项")
        valid = false
    }
    if (domainId.isBlank()) {
        onError("领域标识为必填项")
        valid = false
    }
    if (content.isBlank()) {
        onError("知识内容正文为必填项")
        valid = false
    }
    return valid
}
