package com.ckq.mobile.ui.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.ui.components.CourseSearchBar
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.HighlightFragmentView
import com.ckq.mobile.viewmodel.CourseViewModel

/**
 * 课程内检索页（AND-T-031）
 * 课程内检索（关键词高亮、结果列表）。
 * 满足 FR-02.4。
 */
@Composable
fun CourseSearchPage(
    routerUtil: RouterUtil,
    courseId: String,
    viewModel: CourseViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val results by viewModel.searchResults.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "课程内检索") }) }
    ) { padding ->
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            CourseSearchBar(
                onSearch = { keyword -> if (keyword.isNotEmpty()) viewModel.searchCourse(courseId, keyword) },
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                EmptyState(message = error ?: "检索失败", modifier = Modifier.fillMaxSize())
            } else if (results.isEmpty() && !isLoading) {
                EmptyState(message = "输入关键词检索课程内容", modifier = Modifier.fillMaxSize())
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(results, key = { it.标识 }) { result ->
                        androidx.compose.foundation.layout.Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .clickable { /* 跳转详情 */ }
                        ) {
                            Text(
                                text = result.标题,
                                style = MaterialTheme.typography.titleMedium
                            )
                            HighlightFragmentView(
                                fragment = result.高亮片段,
                                keyword = null,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
