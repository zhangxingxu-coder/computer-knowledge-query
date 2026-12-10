/**
 * 领域映射标识组件
 * 显示知识点所属领域映射标识（FR-02.5）
 */
@ComponentV2
export struct DomainMappingBadge {
  @Param domainName: string = '';
  @Param domainId: string = '';

  build() {
    Row() {
      Text('领域')
        .fontSize(10)
        .fontColor(Color.White)
      Text(this.domainName)
        .fontSize(10)
        .fontColor(Color.White)
        .margin({ left: 4 })
    }
    .padding({ left: 8, right: 8, top: 4, bottom: 4 })
    .backgroundColor($r('app.color.primary_color'))
    .borderRadius(8)
  }
}