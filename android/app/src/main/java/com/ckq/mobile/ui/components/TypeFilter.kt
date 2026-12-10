package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 类型筛选器（AND-T-020）
 * 按内容类型（知识点/课程/著作章节）筛选（FR-04.3）。
 */
@Composable
fun TypeFilter(
    selectedType: String?,
    onTypeSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(null to "全部", "knowledge_point" to "知识点", "course" to "课程", "book_chapter" to "著作章节")
    Row(
        modifier = modifier.padding(horizontal = 8.dp),
    ) {
        options.forEach { (value, label) ->
            FilterChip(
                selected = selectedType == value,
                onClick = { onTypeSelected(value) },
                label = { Text(text = label) },
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
}
