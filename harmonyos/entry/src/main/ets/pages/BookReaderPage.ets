import { RouterUtil, RouteName } from '../router/RouterConfig';
import { ChapterReader } from '../components/ChapterReader';
import { FontSizeControl } from '../components/FontSizeControl';
import { SwipePageDetector } from '../components/SwipePageDetector';
import { ProgressIndicator } from '../components/ProgressIndicator';
import { HighlightText } from '../components/HighlightText';
import { EmptyState } from '../components/EmptyState';
import { BookViewModel } from '../viewmodels/BookViewModel';
import { BookChapterNode } from '../models/BookChapterNode';

/**
 * 著作阅读页
 * ChapterReader 渲染章节正文（FR-03.3）
 * FontSizeControl 字号三档 + SwipePageDetector 左右滑动翻页（MFR-03.1）
 * ProgressIndicator 进度指示
 * 横竖屏切换（MFR-03.4）
 * HighlightText 高亮关键词
 * 调用 API-11 GET /api/v1/books/{bookId}/chapters/{chapterId}?q=高亮关键词
 * 离线缓存（MFR-03.6），阅读进度同步 API-13（MFR-03.2）
 * 阅读偏好持久化（MFR-03.5）
 */
@Entry
@Component
export struct BookReaderPage {
  @State vm: BookViewModel = new BookViewModel();
  @State bookId: string = '';
  @State chapterId: string = '';
  @State keyword: string = '';
  @State catalog: BookChapterNode[] = [];
  @State currentChapterIndex: number = 0;

  aboutToAppear(): void {
    const params: Record<string, string>[] | undefined = RouterUtil.getStack()?.getParamByName(RouteName.BOOK_READER) as Record<string, string>[] | undefined;
    if (params !== undefined && params.length > 0) {
      const param = params[0] as Record<string, string>;
      this.bookId = param.bookId as string;
      this.chapterId = param.chapterId as string;
      if (param.q !== undefined) {
        this.keyword = param.q as string;
      }
    }
    this.vm.initPreferences().then(() => {
      this.vm.loadBookDetail(this.bookId).then(() => {
        if (this.vm.bookDetail !== null) {
          this.catalog = this.vm.bookDetail.目录树;
          this.currentChapterIndex = this.findChapterIndex(this.chapterId);
        }
      });
      this.vm.loadChapterContent(this.bookId, this.chapterId, this.keyword);
    });
  }

  private findChapterIndex(chapterId: string): number {
    for (let i = 0; i < this.catalog.length; i++) {
      if (this.catalog[i].章节标识 === chapterId) {
        return i;
      }
    }
    return 0;
  }

  build() {
    Column() {
      // 顶部导航
      Row() {
        Text('←')
          .fontSize(22)
          .onClick(() => {
            RouterUtil.pop();
          })
        Text('著作阅读')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
        Blank()
        Text('目录')
          .fontSize(14)
          .fontColor($r('app.color.primary_color'))
          .onClick(() => {
            RouterUtil.push(RouteName.BOOK_DETAIL, { bookId: this.bookId });
          })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      if (this.vm.error !== null) {
        EmptyState({
          message: this.vm.error,
          actionText: '返回',
          onAction: () => {
            RouterUtil.pop();
          }
        })
      } else if (this.vm.isLoading && this.vm.chapterContent === null) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else if (this.vm.chapterContent !== null) {
        // 进度指示器
        ProgressIndicator({
          currentChapter: this.currentChapterIndex + 1,
          totalChapters: this.catalog.length > 0 ? this.catalog.length : 1
        })

        // 字号调节控件
        FontSizeControl({
          level: this.vm.fontSizeLevel,
          onLevelChange: (level: string) => {
            this.vm.setFontSizeLevel(level);
          }
        })

        // 章节阅读器 + 翻页手势
        SwipePageDetector({
          onSwipeLeft: () => {
            // 左滑 → 下一章
            this.switchChapter(1);
          },
          onSwipeRight: () => {
            // 右滑 → 上一章
            this.switchChapter(-1);
          }
        }) {
          ChapterReader({
            contentHtml: this.vm.chapterContent.正文HTML,
            highlightFragments: this.vm.chapterContent.高亮片段,
            keyword: this.keyword,
            fontSizeLevel: this.vm.fontSizeLevel
          })
        }
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }

  /**
   * 切换章节（MFR-03.1）
   */
  private switchChapter(direction: number): void {
    if (this.catalog.length === 0) {
      return;
    }
    let newIndex: number = this.currentChapterIndex + direction;
    if (newIndex < 0) {
      newIndex = 0;
    }
    if (newIndex >= this.catalog.length) {
      newIndex = this.catalog.length - 1;
    }
    if (newIndex !== this.currentChapterIndex) {
      this.currentChapterIndex = newIndex;
      const newChapter: BookChapterNode = this.catalog[newIndex];
      this.chapterId = newChapter.章节标识;
      this.vm.loadChapterContent(this.bookId, this.chapterId, this.keyword);
      // 阅读进度同步（MFR-03.2）
      this.vm.updateReadingProgress(this.bookId, this.chapterId);
    }
  }
}