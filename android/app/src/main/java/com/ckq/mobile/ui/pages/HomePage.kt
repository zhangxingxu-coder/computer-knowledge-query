package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.navigation.RouterUtil

/**
 * 首页（AND-T-027）
 * 应用首页，导航入口。查询路径 ≤4 步（NFR-06.1）。
 */
@Composable
fun HomePage(
    routerUtil: RouterUtil,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "计算机知识查询",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "领域知识 · 课程浏览 · 著作阅读 · 全文检索",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = { routerUtil.navigateDomainList() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "领域知识查询")
        }
        Button(
            onClick = { routerUtil.navigateMajorList() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "课程浏览")
        }
        Button(
            onClick = { routerUtil.navigateBookList() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "著作阅读")
        }
        Button(
            onClick = { routerUtil.navigateSearchResult("") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "全文检索")
        }
        Button(
            onClick = { routerUtil.navigateLogin() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "登录")
        }
    }
}
