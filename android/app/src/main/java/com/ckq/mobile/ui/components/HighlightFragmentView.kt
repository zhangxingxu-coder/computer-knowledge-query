package com.ckq.mobile.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 高亮片段视图（AND-T-024）
 * 展示高亮关键词片段（FR-04.5）。
 */
@Composable
fun HighlightFragmentView(
    fragment: String,
    keyword: String?,
    modifier: Modifier = Modifier
) {
    HighlightText(text = fragment, keyword = keyword, modifier = modifier)
}
