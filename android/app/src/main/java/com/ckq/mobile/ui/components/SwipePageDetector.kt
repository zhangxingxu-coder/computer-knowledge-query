package com.ckq.mobile.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGesture
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/**
 * 翻页手势检测器（AND-T-022）
 * 识别左右滑动手势切换章节（MFR-03.1）。
 * pointerInput detectHorizontalDragGesture 识别滑动方向。
 */
@Composable
fun SwipePageDetector(
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val threshold = 100.dp
    androidx.compose.foundation.layout.Box(
        modifier = modifier.pointerInput(Unit) {
            val thresholdPx = threshold.toPx()
            detectHorizontalDragGesture(
                onDragEnd = { _ -> },
                onHorizontalDrag = { change, dragAmount ->
                    change.consume()
                    if (dragAmount > thresholdPx) {
                        onSwipeRight()
                    } else if (dragAmount < -thresholdPx) {
                        onSwipeLeft()
                    }
                }
            )
        }
    ) {
        content()
    }
}
