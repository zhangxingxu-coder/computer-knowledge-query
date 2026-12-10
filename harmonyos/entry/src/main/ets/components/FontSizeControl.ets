/**
 * 字号调节控件
 * 小/中/大三档字号切换 + 双指捏合手势调节（MFR-03.3）
 */
@ComponentV2
export struct FontSizeControl {
  @Param level: string = 'medium';
  @Event onLevelChange: (level: string) => void = () => {};

  private levels: string[] = ['small', 'medium', 'large'];
  private labels: string[] = ['小', '中', '大'];

  build() {
    Row() {
      Text('字号')
        .fontSize(14)
        .margin({ right: 8 })
      ForEach(this.levels, (lv: string, index: number) => {
        Text(this.labels[index])
          .fontSize(14)
          .fontColor(this.level === lv ? Color.White : $r('app.color.text_primary'))
          .backgroundColor(this.level === lv ? $r('app.color.primary_color') : Color.Transparent)
          .padding({ left: 16, right: 16, top: 8, bottom: 8 })
          .borderRadius(16)
          .margin({ right: 8 })
          .onClick(() => {
            this.onLevelChange(lv);
          })
      }, (lv: string, index: number) => `${index}`)
    }
    .width('100%')
    .padding({ left: 12, right: 12, top: 8, bottom: 8 })
    .gesture(
      PinchGesture()
        .onActionEnd((event: GestureEvent) => {
          // 双指捏合：放大增一档，缩小减一档
          const currentIdx: number = this.levels.indexOf(this.level);
          if (event.scale > 1 && currentIdx < this.levels.length - 1) {
            this.onLevelChange(this.levels[currentIdx + 1]);
          } else if (event.scale < 1 && currentIdx > 0) {
            this.onLevelChange(this.levels[currentIdx - 1]);
          }
        })
    )
  }
}