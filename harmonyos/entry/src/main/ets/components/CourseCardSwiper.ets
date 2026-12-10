import { CourseDTO } from '../models/CourseDTO';

/**
 * 课程横向卡片组件
 * 横向滑动卡片展示课程（List direction=Horizontal，MFR-02.1）
 */
@ComponentV2
export struct CourseCardSwiper {
  @Param courses: CourseDTO[] = [];
  @Event onCourseClick: (course: CourseDTO) => void = () => {};

  build() {
    List({ space: 12 }) {
      ForEach(this.courses, (course: CourseDTO) => {
        ListItem() {
          Column() {
            Text(course.课程名称)
              .fontSize(16)
              .fontWeight(FontWeight.Medium)
              .fontColor($r('app.color.text_primary'))
              .maxLines(2)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
            Text(course.课程描述)
              .fontSize(12)
              .fontColor($r('app.color.text_secondary'))
              .maxLines(2)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
              .margin({ top: 8 })
          }
          .width(160)
          .height(120)
          .padding(12)
          .backgroundColor($r('app.color.card_background'))
          .borderRadius(12)
          .justifyContent(FlexAlign.Center)
          .onClick(() => {
            this.onCourseClick(course);
          })
      }
      }, (course: CourseDTO) => course.课程标识)
    }
    .listDirection(Axis.Horizontal)
    .width('100%')
    .height(140)
    .padding({ left: 12, right: 12 })
  }
}