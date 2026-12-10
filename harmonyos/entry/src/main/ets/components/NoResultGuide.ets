/**
 * 无结果引导组件
 * 无结果提示 + 推荐词（FR-04.6）
 */
@ComponentV2
export struct NoResultGuide {
  @Param keyword: string = '';
  @Param hotKeywords: string[] = [];
  @Event onRecommendClick: (word: string) => void = () => {};

  build() {
    Column() {
      Text('未找到相关内容')
        .fontSize(16)
        .fontColor($r('app.color.text_primary'))
      Text(`关键词: ${this.keyword}`)
        .fontSize(12)
        .fontColor($r('app.color.text_secondary'))
        .margin({ top: 4 })

      if (this.hotKeywords.length > 0) {
        Text('热门搜索词')
          .fontSize(13)
          .fontColor($r('app.color.text_secondary'))
          .margin({ top: 16 })
        Flex({ wrap: FlexWrap.Wrap }) {
          ForEach(this.hotKeywords, (word: string, index: number) => {
            Text(word)
              .fontSize(12)
              .fontColor($r('app.color.primary_color'))
              .padding({ left: 12, right: 12, top: 6, bottom: 6 })
              .margin({ right: 8, bottom: 8 })
              .borderRadius(16)
              .backgroundColor($r('app.color.app_background'))
              .onClick(() => {
                this.onRecommendClick(word);
              })
          }, (word: string, index: number) => `${index}`)
        }
        .width('100%')
        .padding({ left: 12, right: 12, top: 8 })
      }
    }
    .width('100%')
    .padding(40)
    .alignItems(HorizontalAlign.Center)
  }
}