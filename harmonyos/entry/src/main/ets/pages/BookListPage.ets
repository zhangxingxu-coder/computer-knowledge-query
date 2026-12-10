import { RouterUtil, RouteName } from '../router/RouterConfig';
import { BookList } from '../components/BookList';
import { EmptyState } from '../components/EmptyState';
import { BookViewModel } from '../viewmodels/BookViewModel';
import { BookDTO } from '../models/BookDTO';

/**
 * 著作列表页
 * 调用 API-09 GET /api/v1/books，展示 ≥10 本著作（FR-03.1）
 */
@Entry
@Component
export struct BookListPage {
  @State vm: BookViewModel = new BookViewModel();

  aboutToAppear(): void {
    this.vm.loadBooks();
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
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      if (this.vm.error !== null) {
        EmptyState({ message: this.vm.error })
      } else if (this.vm.isLoading && this.vm.bookList.length === 0) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else {
        BookList({
          books: this.vm.bookList,
          onBookClick: (book: BookDTO) => {
            RouterUtil.push(RouteName.BOOK_DETAIL, { bookId: book.著作标识 });
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}