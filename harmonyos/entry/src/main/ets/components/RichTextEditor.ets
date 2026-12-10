/**
 * 富文本编辑器组件
 * 触屏适配富文本编辑器，加粗/斜体/列表/标题/链接，输出结构化 HTML（MFR-06.1）
 * 使用 ArkUI RichEditor 组件
 */
@ComponentV2
export struct RichTextEditor {
  @Param content: string = '';
  @Event onContentChange: (html: string) => void = () => {};

  private controller: RichEditorController = new RichEditorController();

  build() {
    Column() {
      // 格式化工具栏
      Row() {
        Button('加粗')
          .height(44)
          .onClick(() => {
            this.controller.updateSpanStyle({ textStyle: { fontWeight: FontWeight.Bold } });
          })
        Button('斜体')
          .height(44)
          .margin({ left: 4 })
          .onClick(() => {
            this.controller.updateSpanStyle({ textStyle: { fontStyle: FontStyle.Italic } });
          })
        Button('标题')
          .height(44)
          .margin({ left: 4 })
          .onClick(() => {
            this.controller.updateSpanStyle({ textStyle: { fontSize: 24 } });
          })
        Button('列表')
          .height(44)
          .margin({ left: 4 })
          .onClick(() => {
            this.controller.addTextSpan('\n• ');
          })
        Button('链接')
          .height(44)
          .margin({ left: 4 })
          .onClick(() => {
            this.controller.addTextSpan('<a href="#">链接</a>');
          })
      }
      .width('100%')
      .padding(8)

      // RichEditor 编辑区
      RichEditor({ controller: this.controller })
        .width('100%')
        .height(200)
        .borderWidth(1)
        .borderColor($r('app.color.divider_color'))
        .onReady(() => {
          if (this.content.length > 0) {
            this.controller.addTextSpan(this.content);
          }
        })
        .onDidChange(() => {
          this.onContentChange(this.content);
        })
    }
    .width('100%')
  }
}