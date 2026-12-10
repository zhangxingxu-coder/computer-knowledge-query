import { KnowledgePointDetailDTO } from '../models/KnowledgePointDetailDTO';
import { HighlightText } from './HighlightText';

/**
 * 知识点详情视图组件
 * 展示定义、核心概念、原理、示例（FR-01.3）
 */
@ComponentV2
export struct KnowledgePointDetailView {
  @Param detail: KnowledgePointDetailDTO | null = null;
  @Param keyword: string = '';

  build() {
    if (this.detail === null) {
      Column() {
        Text('加载中...')
          .fontSize(14)
          .fontColor($r('app.color.text_secondary'))
      }
      .width('100%')
      .padding(40)
    } else {
      Scroll() {
        Column() {
          // 知识点标题
          Text(this.detail.知识点标题)
            .fontSize(20)
            .fontWeight(FontWeight.Bold)
            .fontColor($r('app.color.text_primary'))
            .width('100%')

          // 领域信息
          Text(`领域: ${this.detail.所属领域名称}`)
            .fontSize(12)
            .fontColor($r('app.color.text_secondary'))
            .margin({ top: 4 })

          // 核心概念标签
          if (this.detail.核心概念标签.length > 0) {
            Flex({ wrap: FlexWrap.Wrap }) {
              ForEach(this.detail.核心概念标签, (tag: string, index: number) => {
                Text(tag)
                  .fontSize(11)
                  .fontColor($r('app.color.primary_color'))
                  .padding({ left: 8, right: 8, top: 4, bottom: 4 })
                  .margin({ right: 4, bottom: 4 })
                  .borderRadius(8)
                  .backgroundColor($r('app.color.app_background'))
              }, (tag: string, index: number) => `${index}`)
            }
            .width('100%')
            .margin({ top: 8 })
          }

          // 知识内容正文
          Text('知识内容正文')
            .fontSize(14)
            .fontWeight(FontWeight.Medium)
            .fontColor($r('app.color.text_primary'))
            .width('100%')
            .margin({ top: 16 })

          HighlightText({ text: this.detail.知识内容正文, keyword: this.keyword })

            .width('100%')
            .margin({ top: 8 })
        }
        .width('100%')
        .padding(16)
      }
      .width('100%')
      .layoutWeight(1)
    }
  }
}