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
import com.ckq.mobile.ui.components.CourseCardSwiper
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.RefreshContainer
import com.ckq.mobile.viewmodel.CourseViewModel

/**
 * 课程列表页（AND-T-030）
 * 课程列表（按专业筛选、课程卡片横向滑动浏览 MFR-02.1）。
 * 满足 FR-02.2、MFR-02.1、MFR-02.4。
 */
@Composable
fun CourseListPage(
    routerUtil: RouterUtil,
    majorId: String,
    viewModel: CourseViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val courses by viewModel.courseList.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    androidx.compose.runtime.LaunchedEffect(majorId) {
        viewModel.loadCourses(majorId)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "课程列表") }) }
    ) { padding ->
        RefreshContainer(
            onRefresh = { viewModel.loadCourses(majorId) },
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            if (error != null) {
                EmptyState(message = error ?: "加载失败")
            } else if (courses.isEmpty() && !isLoading) {
                EmptyState(message = "暂无课程数据")
            } else {
                CourseCardSwiper(
                    courses = courses,
                    onCourseClick = { routerUtil.navigateCourseChapter(it) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
