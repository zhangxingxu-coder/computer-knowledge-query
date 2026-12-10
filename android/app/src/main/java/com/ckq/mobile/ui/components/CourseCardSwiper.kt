package com.ckq.mobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.CourseDTO

/**
 * 课程横向卡片（AND-T-023）
 * 横向滑动卡片展示课程（LazyRow + Card，MFR-02.1）。
 */
@Composable
fun CourseCardSwiper(
    courses: List<CourseDTO>,
    onCourseClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        items(courses, key = { it.课程标识 }) { course ->
            Card(
                modifier = Modifier
                    .width(200.dp)
                    .height(120.dp)
                    .clickable { onCourseClick(course.课程标识) },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = course.课程名称,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = course.课程描述,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
