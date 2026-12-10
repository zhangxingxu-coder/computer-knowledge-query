/**
 * 骨架屏组件
 * 页面加载期间展示骨架屏，提升感知性能（NFR-01.2）
 */
@ComponentV2
export struct Skeleton {
  @Param width: Length = '100%';
  @Param height: Length = 16;
  @Param radius: number = 4;

  build() {
    Column()
      .width(this.width)
      .height(this.height)
      .backgroundColor($r('app.color.app_background'))
      .borderRadius(this.radius)
      .animation({
        duration: 1500,
        iterations: -1,
        curve: Curve.EaseInOut
      })
  }
}

/**
 * 骨架屏列表组件
 */
@ComponentV2
export struct SkeletonList {
  @Param count: number = 5;

  build() {
    Column() {
      ForEach(this.buildIndices(), (index: number) => {
        Skeleton({ width: '100%', height: 80, radius: 8 })
          .margin({ bottom: 8 })
      }, (index: number) => `${index}`)
    }
    .width('100%')
    .padding(12)
  }

  private buildIndices(): number[] {
    const indices: number[] = [];
    for (let i = 0; i < this.count; i++) {
      indices.push(i);
    }
    return indices;
  }
}