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
import com.ckq.mobile.ui.components.BookList
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.RefreshContainer
import com.ckq.mobile.viewmodel.BookViewModel

/**
 * 著作列表页（AND-T-033）
 * 著作列表（按领域分类筛选、下拉刷新）。
 * 满足 FR-03.1。
 */
@Composable
fun BookListPage(
    routerUtil: RouterUtil,
    viewModel: BookViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val books by viewModel.bookList.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadBooks()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "著作阅读") }) }
    ) { padding ->
        RefreshContainer(
            onRefresh = { viewModel.loadBooks() },
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            if (error != null) {
                EmptyState(message = error ?: "加载失败")
            } else if (books.isEmpty() && !isLoading) {
                EmptyState(message = "暂无著作数据")
            } else {
                BookList(
                    books = books,
                    onBookClick = { routerUtil.navigateBookDetail(it) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
