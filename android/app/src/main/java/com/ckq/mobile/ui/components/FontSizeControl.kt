package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 字号档位枚举（MFR-03.3/5）。
 */
enum class FontSizeLevel {
    SMALL, MEDIUM, LARGE
}

/**
 * 字号调节控件（AND-T-021）
 * 小/中/大三档字号切换（FR-03.6 / MFR-03.3）。
 */
@Composable
fun FontSizeControl(
    currentLevel: FontSizeLevel,
    onLevelChange: (FontSizeLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    val levels = listOf(FontSizeLevel.SMALL, FontSizeLevel.MEDIUM, FontSizeLevel.LARGE)
    val labels = mapOf(
        FontSizeLevel.SMALL to "小",
        FontSizeLevel.MEDIUM to "中",
        FontSizeLevel.LARGE to "大"
    )
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        levels.forEach { level ->
            Button(
                onClick = { onLevelChange(level) },
                colors = if (level == currentLevel) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text(text = labels[level]!!)
            }
        }
    }
}

/**
 * 字号档位 → 实际 sp 值。
 */
fun fontSizeLevelToSp(level: FontSizeLevel): Int = when (level) {
    FontSizeLevel.SMALL -> 14
    FontSizeLevel.MEDIUM -> 18
    FontSizeLevel.LARGE -> 22
}
