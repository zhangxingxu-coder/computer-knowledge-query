/**
 * 翻页手势检测器组件
 * 识别左右滑动手势切换章节（MFR-03.1）
 */
@ComponentV2
export struct SwipePageDetector {
  @Event onSwipeLeft: () => void = () => {};
  @Event onSwipeRight: () => void = () => {};
  @BuilderParam content: () => void;

  build() {
    Column() {
      this.content();
    }
    .width('100%')
    .height('100%')
    .gesture(
      PanGesture({ direction: PanDirection.Horizontal })
        .onActionEnd((event: GestureEvent) => {
          if (event.offsetX < -50) {
            // 左滑 → 下一章
            this.onSwipeLeft();
          } else if (event.offsetX > 50) {
            // 右滑 → 上一章
            this.onSwipeRight();
          }
        })
    )
  }
}