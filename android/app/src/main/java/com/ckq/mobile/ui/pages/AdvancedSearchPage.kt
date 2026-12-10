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
import com.ckq.mobile.ui.components.AdvancedSearchForm
import com.ckq.mobile.viewmodel.SearchViewModel

/**
 * 高级检索页（AND-T-036）
 * 高级检索（领域/课程/著作/类型组合筛选 FR-04.4）。
 */
@Composable
fun AdvancedSearchPage(
    routerUtil: RouterUtil,
    viewModel: SearchViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "高级检索") }) }
    ) { padding ->
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            AdvancedSearchForm(
                domains = emptyList(), // 领域列表由 DomainViewModel 提供，此处简化
                onSearch = { domainId, courseId, bookId, type, keyword ->
                    viewModel.advancedSearch(
                        domainId = domainId,
                        courseId = courseId,
                        bookId = bookId,
                        type = type,
                        keyword = keyword
                    )
                    routerUtil.navigateSearchResult(keyword ?: "", type)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
