import { KnowledgePointRefDTO } from '../models/KnowledgePointRefDTO';

/**
 * 关联推荐列表组件
 * 展示 ≥3 条跨领域关联知识点（FR-01.5）
 */
@ComponentV2
export struct RelatedKnowledgeList {
  @Param relatedPoints: KnowledgePointRefDTO[] = [];
  @Event onRelatedClick: (kp: KnowledgePointRefDTO) => void = () => {};

  build() {
    Column() {
      Text('关联知识点推荐')
        .fontSize(14)
        .fontWeight(FontWeight.Medium)
        .fontColor($r('app.color.text_primary'))
        .width('100%')

      ForEach(this.relatedPoints, (kp: KnowledgePointRefDTO) => {
        Row() {
          Column() {
            Text(kp.知识点标题)
              .fontSize(14)
              .fontColor($r('app.color.primary_color'))
            Text(`领域: ${kp.所属领域名称}`)
              .fontSize(11)
              .fontColor($r('app.color.text_secondary'))
              .margin({ top: 2 })
          }
          .layoutWeight(1)
          Text('→')
            .fontSize(16)
            .fontColor($r('app.color.text_secondary'))
        }
        .width('100%')
        .padding(12)
        .margin({ top: 8 })
        .backgroundColor($r('app.color.card_background'))
        .borderRadius(8)
        .onClick(() => {
          this.onRelatedClick(kp);
        })
      }, (kp: KnowledgePointRefDTO) => kp.知识点标识)
    }
    .width('100%')
    .padding(16)
  }
}