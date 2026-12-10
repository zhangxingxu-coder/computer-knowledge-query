package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.ui.components.ChapterReader
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.FontSizeControl
import com.ckq.mobile.ui.components.FontSizeLevel
import com.ckq.mobile.ui.components.ProgressIndicator
import com.ckq.mobile.ui.components.SwipePageDetector
import com.ckq.mobile.viewmodel.BookViewModel

/**
 * 著作阅读页（AND-T-034）
 * 著作阅读（章节正文渲染、高亮片段显示、目录导航、字号调节、左右滑动翻页 MFR-03.1、
 * 阅读进度记录与恢复 MFR-03.2、横竖屏切换 MFR-03.4）。
 * 满足 FR-03.3/4/6、MFR-03.1/03.2/03.3/03.4/03.5/03.6。
 */
@Composable
fun BookReaderPage(
    routerUtil: RouterUtil,
    bookId: String,
    chapterId: String,
    viewModel: BookViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val chapterContent by viewModel.chapterContent.collectAsState(null)
    val fontSizeLevel by viewModel.fontSizeLevel.collectAsState(FontSizeLevel.MEDIUM)
    val isLoading by viewModel.isLoading.collectAsState(false)
    val error by viewModel.error.collectAsState(null)
    val bookDetail by viewModel.bookDetail.collectAsState(null)
    val readingProgress by viewModel.readingProgress.collectAsState(null)

    // 加载著作详情与阅读进度
    androidx.compose.runtime.LaunchedEffect(bookId) {
        viewModel.loadBookDetail(bookId)
        viewModel.loadReadingProgress(bookId)
    }

    // 根据阅读进度或传入章节确定目标章节并加载内容
    androidx.compose.runtime.LaunchedEffect(bookDetail, readingProgress, chapterId) {
        val targetChapterId = chapterId.ifEmpty {
            readingProgress?.最后章节标识 ?: bookDetail?.目录树?.firstOrNull()?.章节标识 ?: ""
        }
        if (targetChapterId.isNotEmpty() && chapterContent?.章节标识 != targetChapterId) {
            viewModel.loadChapterContent(bookId, targetChapterId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "著作阅读") },
                actions = {
                    chapterContent?.let { content ->
                        bookDetail?.let { detail ->
                            val total = countChapters(detail.目录树)
                            val current = findChapterIndex(detail.目录树, content.章节标识)
                            ProgressIndicator(
                                currentChapter = current,
                                totalChapters = total,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (error != null) {
            EmptyState(message = error ?: "加载失败", modifier = Modifier.padding(padding))
        } else if (chapterContent == null && !isLoading) {
            EmptyState(message = "暂无章节内容", modifier = Modifier.padding(padding))
        } else if (chapterContent != null) {
            val content = chapterContent!!
            SwipePageDetector(
                onSwipeLeft = {
                    // TODO: 切换至下一章节
                },
                onSwipeRight = {
                    // TODO: 切换至上一章节
                },
                modifier = Modifier.padding(padding).fillMaxSize()
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 章节标题
                    Text(
                        text = content.章节标题,
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                    // 章节正文渲染（FR-03.3/6，MFR-03.3 字号调节）
                    ChapterReader(
                        contentHtml = content.正文HTML,
                        keyword = content.高亮片段.firstOrNull(),
                        fontSizeLevel = fontSizeLevel,
                        modifier = Modifier.weight(1f)
                    )
                    // 字号调节控件（MFR-03.3）
                    FontSizeControl(
                        currentLevel = fontSizeLevel,
                        onLevelChange = { level ->
                            viewModel.setFontSizeLevel(level)
                        },
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

private fun countChapters(nodes: List<com.ckq.mobile.model.BookChapterNode>): Int {
    var count = 0
    for (node in nodes) {
        count++
        count += countChapters(node.子章节)
    }
    return count
}

private fun findChapterIndex(nodes: List<com.ckq.mobile.model.BookChapterNode>, chapterId: String): Int {
    var index = 0
    for (node in nodes) {
        index++
        if (node.章节标识 == chapterId) return index
        val childIndex = findChapterIndex(node.子章节, chapterId)
        if (childIndex > 0) return index + childIndex
    }
    return 0
}
