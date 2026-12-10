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
import com.ckq.mobile.ui.components.CourseChapterTree
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.viewmodel.CourseViewModel

/**
 * 课程章节页（AND-T-031）
 * 课程章节树（可折叠、手势导航 MFR-02.2）。
 * 满足 FR-02.3、MFR-02.2。
 */
@Composable
fun CourseChapterPage(
    routerUtil: RouterUtil,
    courseId: String,
    viewModel: CourseViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val chapterTree by viewModel.chapterTree.collectAsState(emptyList())
    val expandedChapters by viewModel.expandedChapters.collectAsState(emptySet())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    androidx.compose.runtime.LaunchedEffect(courseId) {
        viewModel.loadCourseChapters(courseId)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "课程章节") }) }
    ) { padding ->
        if (error != null) {
            EmptyState(message = error ?: "加载失败", modifier = Modifier.padding(padding))
        } else if (chapterTree.isEmpty() && !isLoading) {
            EmptyState(message = "暂无章节数据", modifier = Modifier.padding(padding))
        } else {
            CourseChapterTree(
                nodes = chapterTree,
                expandedChapters = expandedChapters,
                onToggleChapter = { viewModel.toggleChapter(it) },
                onChapterClick = { /* 章节内容展示 */ },
                modifier = Modifier.padding(padding).fillMaxSize()
            )
        }
    }
}
