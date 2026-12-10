import { MajorDTO } from '../models/MajorDTO';

/**
 * 专业列表组件
 * 展示 ≥5 个专业（FR-02.1）
 */
@ComponentV2
export struct MajorList {
  @Param majors: MajorDTO[] = [];
  @Event onMajorClick: (major: MajorDTO) => void = () => {};

  build() {
    List({ space: 8 }) {
      ForEach(this.majors, (major: MajorDTO) => {
        ListItem() {
          Column() {
            Text(major.专业名称)
              .fontSize(16)
              .fontWeight(FontWeight.Medium)
              .fontColor($r('app.color.text_primary'))
            Text(major.专业描述)
              .fontSize(12)
              .fontColor($r('app.color.text_secondary'))
              .margin({ top: 4 })
          }
          .width('100%')
          .padding(12)
          .backgroundColor($r('app.color.card_background'))
          .borderRadius(8)
          .onClick(() => {
            this.onMajorClick(major);
          })
        }
      }, (major: MajorDTO) => major.专业标识)
    }
    .width('100%')
    .layoutWeight(1)
  }
}