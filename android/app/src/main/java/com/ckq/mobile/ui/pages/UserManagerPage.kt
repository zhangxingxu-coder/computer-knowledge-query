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
import com.ckq.mobile.ui.components.UserManagerList
import com.ckq.mobile.viewmodel.AuthViewModel

/**
 * 用户管理页（AND-T-038）
 * 用户管理（用户列表 + 启用/禁用操作 API-29）。
 * 满足 FR-05.2、API-27/28/29。
 */
@Composable
fun UserManagerPage(
    routerUtil: RouterUtil,
    viewModel: AuthViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val users by viewModel.users.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "用户管理") }) }
    ) { padding ->
        if (error != null) {
            EmptyState(message = error ?: "加载失败", modifier = Modifier.padding(padding))
        } else if (users.isEmpty() && !isLoading) {
            EmptyState(message = "暂无用户数据", modifier = Modifier.padding(padding))
        } else {
            UserManagerList(
                users = users,
                onToggleStatus = { userId ->
                    val user = users.find { it.用户标识 == userId }
                    if (user != null) {
                        viewModel.toggleUserStatus(userId, user.状态)
                    }
                },
                modifier = Modifier.padding(padding).fillMaxSize()
            )
        }
    }
}
