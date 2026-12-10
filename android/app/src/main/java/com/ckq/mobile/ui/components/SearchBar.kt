package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ckq.mobile.R
import com.ckq.mobile.platform.SpeechRecognizerUtil

/**
 * 搜索框（含语音）（AND-T-020）
 * 关键词输入 + 语音输入按钮（调用 SpeechRecognizerUtil，MFR-04.1）。
 */
@Composable
fun SearchBar(
    onSearch: (String) -> Unit,
    speechRecognizerUtil: SpeechRecognizerUtil,
    modifier: Modifier = Modifier,
    initialKeyword: String = "",
    history: List<String> = emptyList()
) {
    var keyword by remember { mutableStateOf(initialKeyword) }
    val context = LocalContext.current
    var showHistory by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = keyword,
            onValueChange = { keyword = it; showHistory = true },
            label = { Text(text = stringResource(id = R.string.search)) },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { onSearch(keyword) }
            ),
            trailingIcon = {
                if (keyword.isNotEmpty()) {
                    IconButton(onClick = { keyword = "" }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Clear,
                            contentDescription = "清除"
                        )
                    }
                }
            }
        )
        IconButton(
            onClick = {
                if (speechRecognizerUtil.isAvailable()) {
                    // 语音识别启动（由 Activity 处理结果回调）
                    val intent = speechRecognizerUtil.buildRecognizerIntent()
                    (context as? android.app.Activity)?.startActivityForResult(intent, 1001)
                }
            }
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Mic,
                contentDescription = stringResource(id = R.string.voice_input)
            )
        }
        IconButton(onClick = { onSearch(keyword) }) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Search,
                contentDescription = "搜索"
            )
        }
    }
}
