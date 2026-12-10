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
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.ui.components.BookInfoView
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.viewmodel.BookViewModel

/**
 * 著作信息页（AND-T-033）
 * 著作信息展示（书名、作者、简介、领域分类、目录 FR-03.2）。
 * 满足 FR-03.2、FR-03.7。
 */
@Composable
fun BookDetailPage(
    routerUtil: RouterUtil,
    bookId: String,
    viewModel: BookViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val bookDetail by viewModel.bookDetail.collectAsState(null)
    val expandedChapters by viewModel.expandedChapters.collectAsState(emptySet())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    androidx.compose.runtime.LaunchedEffect(bookId) {
        viewModel.loadBookDetail(bookId)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "著作信息") }) }
    ) { padding ->
        if (error != null) {
            EmptyState(message = error ?: "加载失败", modifier = Modifier.padding(padding))
        } else if (bookDetail == null && !isLoading) {
            EmptyState(message = "暂无著作信息", modifier = Modifier.padding(padding))
        } else if (bookDetail != null) {
            BookInfoView(
                bookDetail = bookDetail!!,
                onChapterClick = { routerUtil.navigateBookReader(bookId, it) },
                modifier = Modifier.padding(padding).fillMaxSize()
            )
        }
    }
}
