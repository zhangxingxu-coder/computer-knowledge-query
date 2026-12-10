@ComponentV2
export struct EmptyState {
  @Param message: string = '暂无数据';
  @Param actionText: string = '';
  @Event onAction: () => void = () => {};

  build() {
    Column() {
      Text('📭')
        .fontSize(48)
        .margin({ bottom: 12 })
      Text(this.message)
        .fontSize(14)
        .fontColor($r('app.color.text_secondary'))
        .textAlign(TextAlign.Center)
      if (this.actionText.length > 0) {
        Button(this.actionText)
          .type(ButtonType.Capsule)
          .margin({ top: 16 })
          .width(120)
          .height(40)
          .onClick(() => {
            this.onAction();
          })
      }
    }
    .width('100%')
    .padding(40)
    .justifyContent(FlexAlign.Center)
  }
}