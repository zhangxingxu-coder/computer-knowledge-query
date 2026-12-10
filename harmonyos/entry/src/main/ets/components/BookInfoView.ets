import { BookDetailDTO } from '../models/BookDetailDTO';

/**
 * 著作信息视图组件
 * 书名、作者、简介、领域分类（FR-03.2）
 */
@ComponentV2
export struct BookInfoView {
  @Param detail: BookDetailDTO | null = null;

  build() {
    if (this.detail === null) {
      Column() {
        Text('加载中...')
          .fontSize(14)
      }
      .width('100%')
      .padding(16)
    } else {
      Column() {
        Text(this.detail.书名)
          .fontSize(22)
          .fontWeight(FontWeight.Bold)
          .fontColor($r('app.color.text_primary'))
          .width('100%')
        Text(`作者: ${this.detail.作者}`)
          .fontSize(14)
          .fontColor($r('app.color.text_secondary'))
          .margin({ top: 8 })
        Text(`领域分类: ${this.detail.领域分类名称}`)
          .fontSize(13)
          .fontColor($r('app.color.text_secondary'))
          .margin({ top: 4 })
        Text(this.detail.简介)
          .fontSize(14)
          .fontColor($r('app.color.text_primary'))
          .lineHeight(22)
          .margin({ top: 12 })
        Text(`状态: ${this.detail.上架状态}`)
          .fontSize(12)
          .fontColor(this.detail.上架状态 === '上架' ? $r('app.color.success_color') : $r('app.color.error_color'))
          .margin({ top: 8 })
      }
      .width('100%')
      .padding(16)
      .backgroundColor($r('app.color.card_background'))
      .borderRadius(12)
    }
  }
}