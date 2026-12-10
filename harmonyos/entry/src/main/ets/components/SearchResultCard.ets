import { SearchResultItem } from '../models/SearchResultDTO';
import { HighlightText } from './HighlightText';

/**
 * 搜索结果卡片组件
 * 点击跳转详情（MFR-04.3）
 */
@ComponentV2
export struct SearchResultCard {
  @Param item: SearchResultItem = {} as SearchResultItem;
  @Param keyword: string = '';
  @Event onResultClick: () => void = () => {};

  build() {
    Column() {
      Row() {
        Text(this.getTypeLabel())
          .fontSize(10)
          .fontColor(Color.White)
          .backgroundColor(this.getTypeColor())
          .padding({ left: 6, right: 6, top: 2, bottom: 2 })
          .borderRadius(4)
        Text(`相关度: ${this.item.相关度评分.toFixed(2)}`)
          .fontSize(10)
          .fontColor($r('app.color.text_secondary'))
          .margin({ left: 8 })
      }
      .width('100%')

      HighlightText({ text: this.item.标题, keyword: this.keyword })
        .margin({ top: 8 })


      if (this.item.高亮片段.length > 0) {
        HighlightText({ text: this.item.高亮片段, keyword: this.keyword })
          .margin({ top: 4 })

      }
    }
    .width('100%')
    .padding(12)
    .backgroundColor($r('app.color.card_background'))
    .borderRadius(8)
    .onClick(() => {
      this.onResultClick();
    })
  }

  private getTypeLabel(): string {
    switch (this.item.内容类型) {
      case 'knowledge_point': return '知识点';
      case 'course': return '课程';
      case 'book_chapter': return '著作章节';
      default: return this.item.内容类型;
    }
  }

  private getTypeColor(): string {
    switch (this.item.内容类型) {
      case 'knowledge_point': return '#007DFF';
      case 'course': return '#64BB5C';
      case 'book_chapter': return '#FA9A3F';
      default: return '#999999';
    }
  }
}