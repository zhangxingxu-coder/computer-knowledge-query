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
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.MajorList
import com.ckq.mobile.viewmodel.CourseViewModel

/**
 * 专业列表页（AND-T-030）
 * 专业列表（≥5 个专业，FR-02.1）。
 */
@Composable
fun MajorListPage(
    routerUtil: RouterUtil,
    viewModel: CourseViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val majors by viewModel.majorList.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadMajors()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "专业列表") }) }
    ) { padding ->
        if (error != null) {
            EmptyState(message = error ?: "加载失败", modifier = Modifier.padding(padding))
        } else if (majors.isEmpty() && !isLoading) {
            EmptyState(message = "暂无专业数据", modifier = Modifier.padding(padding))
        } else {
            MajorList(
                majors = majors,
                onMajorClick = { routerUtil.navigateCourseList(it) },
                modifier = Modifier.padding(padding).fillMaxSize()
            )
        }
    }
}
