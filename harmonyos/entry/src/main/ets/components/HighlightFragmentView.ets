/**
 * 高亮片段视图组件
 * 展示高亮关键词片段（FR-04.5）
 */
@ComponentV2
export struct HighlightFragmentView {
  @Param fragments: string[] = [];
  @Param keyword: string = '';

  build() {
    Column() {
      ForEach(this.fragments, (fragment: string, index: number) => {
        Text() {
          // 简单高亮：直接展示片段，关键词已由后端高亮标记
          Text(fragment)
            .fontSize(13)
            .fontColor($r('app.color.text_primary'))
        }
        .width('100%')
        .padding(8)
        .margin({ bottom: 4 })
        .backgroundColor($r('app.color.highlight_color'))
        .borderRadius(4)
      }, (fragment: string, index: number) => `${index}`)
    }
    .width('100%')
  }
}