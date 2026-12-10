/**
 * 类型筛选器组件
 * 按内容类型（知识点/课程/著作章节）筛选（FR-04.3）
 */
@ComponentV2
export struct TypeFilter {
  @Param selectedType: string = '';
  @Event onTypeChange: (type: string) => void = () => {};

  private types: string[] = ['', 'knowledge_point', 'course', 'book_chapter'];
  private labels: string[] = ['全部', '知识点', '课程', '著作章节'];

  build() {
    Row() {
      ForEach(this.types, (type: string, index: number) => {
        Text(this.labels[index])
          .fontSize(13)
          .fontColor(this.selectedType === type ? Color.White : $r('app.color.text_primary'))
          .backgroundColor(this.selectedType === type ? $r('app.color.primary_color') : Color.Transparent)
          .padding({ left: 12, right: 12, top: 6, bottom: 6 })
          .borderRadius(16)
          .margin({ right: 8 })
          .onClick(() => {
            this.onTypeChange(type);
          })
      }, (type: string, index: number) => `${index}`)
    }
    .width('100%')
    .padding({ left: 12, right: 12, top: 8, bottom: 8 })
  }
}