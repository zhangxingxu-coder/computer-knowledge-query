package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.BookDetailDTO

/**
 * 著作信息视图（design.md §5.3.2）
 * 书名、作者、简介、领域分类、目录（FR-03.2）。
 */
@Composable
fun BookInfoView(
    bookDetail: BookDetailDTO,
    onChapterClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = bookDetail.书名,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "作者: ${bookDetail.作者}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "领域分类: ${bookDetail.领域分类名称}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = bookDetail.简介,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
        // 目录树
        BookCatalogTree(
            nodes = bookDetail.目录树,
            onChapterClick = onChapterClick,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
