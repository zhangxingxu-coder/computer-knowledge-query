import { RouterUtil, RouteName } from '../router/RouterConfig';
import { BookInfoView } from '../components/BookInfoView';
import { BookCatalogTree } from '../components/BookCatalogTree';
import { EmptyState } from '../components/EmptyState';
import { BookViewModel } from '../viewmodels/BookViewModel';
import { BookChapterNode } from '../models/BookChapterNode';

/**
 * 著作信息页
 * BookInfoView 书名/作者/简介/领域分类（FR-03.2）
 * BookCatalogTree 可折叠目录树（FR-03.4）点击跳转章节
 * 调用 API-10 GET /api/v1/books/{bookId}
 * 已登录时 API-12 查询阅读进度（FR-03.5）
 */
@Entry
@Component
export struct BookDetailPage {
  @State vm: BookViewModel = new BookViewModel();
  @State bookId: string = '';

  aboutToAppear(): void {
    const params: Record<string, string>[] | undefined = RouterUtil.getStack()?.getParamByName(RouteName.BOOK_DETAIL) as Record<string, string>[] | undefined;
    if (params !== undefined && params.length > 0) {
      const param = params[0] as Record<string, string>;
      this.bookId = param.bookId as string;
    }
    this.vm.loadBookDetail(this.bookId);
    this.vm.loadReadingProgress(this.bookId);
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
        Text('著作信息')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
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
      } else if (this.vm.isLoading && this.vm.bookDetail === null) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else if (this.vm.bookDetail !== null) {
        Scroll() {
          Column() {
            // 著作信息
            BookInfoView({ detail: this.vm.bookDetail })

            // 阅读进度提示
            if (this.vm.readingProgress !== null && this.vm.readingProgress.最后章节标识.length > 0) {
              Text(`上次阅读至章节: ${this.vm.readingProgress.最后章节标识}`)
                .fontSize(12)
                .fontColor($r('app.color.text_secondary'))
                .margin({ top: 8, left: 16 })
            }

            // 目录树
            Text('目录')
              .fontSize(14)
              .fontWeight(FontWeight.Medium)
              .width('100%')
              .padding({ left: 16, top: 16, bottom: 8 })

            BookCatalogTree({
              nodes: this.vm.bookDetail.目录树,
              expandedChapters: this.vm.expandedChapters,
              onChapterToggle: (chapterId: string) => {
                this.vm.toggleChapter(chapterId);
              },
              onChapterClick: (chapter: BookChapterNode) => {
                RouterUtil.push(RouteName.BOOK_READER, {
                  bookId: this.bookId,
                  chapterId: chapter.章节标识
                });
              }
            })
          }
          .width('100%')
        }
        .width('100%')
        .layoutWeight(1)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}