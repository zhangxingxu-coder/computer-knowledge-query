/**
 * 字段校验提示组件
 * 缺失字段提示（FR-06.4）
 */
@ComponentV2
export struct ValidationHint {
  @Param field: string = '';
  @Param errors: string[] = [];

  build() {
    if (this.errors.includes(this.field)) {
      Text(`${this.field}为必填项`)
        .fontSize(12)
        .fontColor($r('app.color.error_color'))
        .margin({ top: 4 })
    }
  }
}