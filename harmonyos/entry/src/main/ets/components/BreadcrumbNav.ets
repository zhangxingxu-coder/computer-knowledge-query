import { BreadcrumbItem } from '../models/BreadcrumbItem';

/**
 * 面包屑导航组件
 * 显示领域→主题→子主题→知识点面包屑路径（FR-01.4）
 */
@ComponentV2
export struct BreadcrumbNav {
  @Param items: BreadcrumbItem[] = [];

  build() {
    Row() {
      ForEach(this.items, (item: BreadcrumbItem, index: number) => {
        Text(item.name)
          .fontSize(13)
          .fontColor($r('app.color.primary_color'))
          .onClick(() => {
            // 面包屑点击跳转由父组件处理
          })
        if (index < this.items.length - 1) {
          Text(' > ')
            .fontSize(13)
            .fontColor($r('app.color.text_secondary'))
            .margin({ left: 2, right: 2 })
        }
      }, (item: BreadcrumbItem, index: number) => `${index}`)
    }
    .width('100%')
    .padding({ left: 12, right: 12, top: 8, bottom: 8 })
  }
}