import { BookDTO } from '../models/BookDTO';

/**
 * 著作列表组件
 * 展示 ≥10 本著作（FR-03.1）
 */
@ComponentV2
export struct BookList {
  @Param books: BookDTO[] = [];
  @Event onBookClick: (book: BookDTO) => void = () => {};

  build() {
    List({ space: 8 }) {
      ForEach(this.books, (book: BookDTO) => {
        ListItem() {
          Row() {
            Column() {
              Text(book.书名)
                .fontSize(16)
                .fontWeight(FontWeight.Medium)
                .fontColor($r('app.color.text_primary'))
              Text(`作者: ${book.作者}`)
                .fontSize(12)
                .fontColor($r('app.color.text_secondary'))
                .margin({ top: 4 })
              Text(`领域: ${book.领域分类名称}`)
                .fontSize(12)
                .fontColor($r('app.color.text_secondary'))
                .margin({ top: 2 })
            }
            .layoutWeight(1)
            Text(book.上架状态)
              .fontSize(12)
              .fontColor(book.上架状态 === '上架' ? $r('app.color.success_color') : $r('app.color.error_color'))
          }
          .width('100%')
          .padding(12)
          .backgroundColor($r('app.color.card_background'))
          .borderRadius(8)
          .onClick(() => {
            this.onBookClick(book);
          })
        }
      }, (book: BookDTO) => book.著作标识)
    }
    .width('100%')
    .layoutWeight(1)
  }
}