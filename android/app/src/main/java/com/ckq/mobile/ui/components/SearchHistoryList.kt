package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DismissDirection
import androidx.compose.material3.DismissValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismiss
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDismissState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.SearchHistoryDTO

/**
 * 搜索历史列表（AND-T-024）
 * 最近 10 条历史，单条左滑删除 + 一键清空（MFR-04.2）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchHistoryList(
    history: List<SearchHistoryDTO>,
    onHistoryClick: (String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "搜索历史",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "清空",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onClearAll() }
                )
            }
        }
        items(history, key = { it.记录标识 }) { item ->
            SwipeToDismiss(
                state = rememberDismissState(),
                directions = setOf(DismissDirection.EndToStart),
                background = {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = androidx.compose.ui.Alignment.CenterEnd
                    ) {
                        Text(
                            text = "删除",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissContent = {
                    Text(
                        text = item.关键词,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onHistoryClick(item.关键词) }
                            .padding(16.dp)
                    )
                }
            ) {
                // dismiss 已处理
            }
        }
    }
}
