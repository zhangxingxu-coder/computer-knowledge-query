import { CourseChapterNode } from '../models/CourseChapterNode';

/**
 * 课程章节树组件
 * 可折叠章节树，手势导航（MFR-02.2）
 */
@ComponentV2
export struct CourseChapterTree {
  @Param nodes: CourseChapterNode[] = [];
  @Param expandedChapters: Set<string> = new Set<string>();
  @Event onChapterToggle: (chapterId: string) => void = () => {};
  @Event onChapterClick: (chapter: CourseChapterNode) => void = () => {};
  @Event onSwipeBack: () => void = () => {};

  build() {
    Column() {
      ForEach(this.nodes, (node: CourseChapterNode) => {
        this.ChapterNode(node, 0)
      }, (node: CourseChapterNode) => node.章节标识)
    }
    .width('100%')
    .gesture(
      PanGesture({ direction: PanDirection.Horizontal })
        .onActionEnd((event: GestureEvent) => {
          if (event.offsetX > 50) {
            // 右滑返回上级
            this.onSwipeBack();
          }
        })
    )
  }

  @Builder
  ChapterNode(node: CourseChapterNode, depth: number) {
    Column() {
      Row() {
        Text(this.expandedChapters.has(node.章节标识) ? '▼' : '▶')
          .fontSize(12)
          .width(24)
          .textAlign(TextAlign.Center)
        Text(node.章节标题)
          .fontSize(15)
          .fontColor($r('app.color.text_primary'))
          .margin({ left: 8 })
      }
      .width('100%')
      .height(44)
      .padding({ left: 12 + depth * 24 })
      .onClick(() => {
        this.onChapterToggle(node.章节标识);
      })

      if (this.expandedChapters.has(node.章节标识)) {
        // 章节内容
        if (node.章节内容.length > 0) {
          Text(node.章节内容)
            .fontSize(13)
            .fontColor($r('app.color.text_secondary'))
            .width('100%')
            .padding({ left: 36 + depth * 24, right: 12, top: 4, bottom: 8 })
            .onClick(() => {
              this.onChapterClick(node);
            })
        }
        // 子章节
        ForEach(node.子章节, (child: CourseChapterNode) => {
          this.ChapterNode(child, depth + 1)
        }, (child: CourseChapterNode) => child.章节标识)
      }
    }
    .width('100%')
  }
}