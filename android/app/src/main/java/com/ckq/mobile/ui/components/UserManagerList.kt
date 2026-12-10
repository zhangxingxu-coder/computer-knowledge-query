package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.UserDTO

/**
 * 用户管理列表（AND-T-025）
 * 用户列表 + 启用/禁用操作（API-29）。
 */
@Composable
fun UserManagerList(
    users: List<UserDTO>,
    onToggleStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(users, key = { it.用户标识 }) { user ->
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.padding(12.dp)
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = user.账号,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "角色: ${user.角色} | 状态: ${user.状态}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                androidx.compose.material3.Button(
                    onClick = { onToggleStatus(user.用户标识) }
                ) {
                    Text(
                        text = if (user.状态 == "启用") "禁用" else "启用"
                    )
                }
            }
        }
    }
}
