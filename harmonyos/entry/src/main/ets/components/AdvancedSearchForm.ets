/**
 * 高级检索表单组件
 * 领域/课程/著作/类型组合筛选（FR-04.4）
 */
@ComponentV2
export struct AdvancedSearchForm {
  @Param keyword: string = '';
  @Param domainId: string = '';
  @Param courseId: string = '';
  @Param bookId: string = '';
  @Param type: string = '';
  @Event onKeywordChange: (v: string) => void = () => {};
  @Event onDomainChange: (v: string) => void = () => {};
  @Event onCourseChange: (v: string) => void = () => {};
  @Event onBookChange: (v: string) => void = () => {};
  @Event onTypeChange: (v: string) => void = () => {};
  @Event onSubmit: () => void = () => {};

  build() {
    Column() {
      Text('高级检索')
        .fontSize(16)
        .fontWeight(FontWeight.Medium)
        .margin({ bottom: 12 })

      TextInput({ text: this.keyword, placeholder: '关键词' })
        .height(44)
        .onChange((v: string) => {
          this.onKeywordChange(v);
        })

      TextInput({ text: this.domainId, placeholder: '领域标识' })
        .height(44)
        .margin({ top: 8 })
        .onChange((v: string) => {
          this.onDomainChange(v);
        })

      TextInput({ text: this.courseId, placeholder: '课程标识' })
        .height(44)
        .margin({ top: 8 })
        .onChange((v: string) => {
          this.onCourseChange(v);
        })

      TextInput({ text: this.bookId, placeholder: '著作标识' })
        .height(44)
        .margin({ top: 8 })
        .onChange((v: string) => {
          this.onBookChange(v);
        })

      // 类型筛选
      Row() {
        Text('类型')
          .fontSize(14)
          .width(60)
        Text(this.type.length > 0 ? this.type : '全部')
          .fontSize(14)
          .layoutWeight(1)
        Text('选择')
          .fontSize(12)
          .fontColor($r('app.color.primary_color'))
          .onClick(() => {
            // 循环切换类型
            const types: string[] = ['', 'knowledge_point', 'course', 'book_chapter'];
            const idx: number = types.indexOf(this.type);
            this.onTypeChange(types[(idx + 1) % types.length]);
          })
      }
      .width('100%')
      .height(44)
      .margin({ top: 8 })

      Button('检索')
        .width('100%')
        .height(44)
        .margin({ top: 16 })
        .onClick(() => {
          this.onSubmit();
        })
    }
    .width('100%')
    .padding(16)
    .backgroundColor($r('app.color.card_background'))
    .borderRadius(12)
  }
}