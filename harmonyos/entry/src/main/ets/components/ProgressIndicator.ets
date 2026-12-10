/**
 * 阅读进度指示器
 * 显示当前章节位置与总章节进度
 */
@ComponentV2
export struct ProgressIndicator {
  @Param currentChapter: number = 0;
  @Param totalChapters: number = 0;

  build() {
    Column() {
      Progress({ value: this.currentChapter, total: this.totalChapters > 0 ? this.totalChapters : 1 })
        .width('100%')
        .color($r('app.color.primary_color'))
      Text(`第 ${this.currentChapter} 章 / 共 ${this.totalChapters} 章`)
        .fontSize(12)
        .fontColor($r('app.color.text_secondary'))
        .margin({ top: 4 })
    }
    .width('100%')
    .padding({ left: 12, right: 12, top: 8, bottom: 8 })
  }
}