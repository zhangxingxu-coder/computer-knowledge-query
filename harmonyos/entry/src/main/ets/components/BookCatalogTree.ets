import { BookChapterNode } from '../models/BookChapterNode';

/**
 * 可折叠目录树组件
 * 点击跳转任意章节（FR-03.4）
 */
@ComponentV2
export struct BookCatalogTree {
  @Param nodes: BookChapterNode[] = [];
  @Param expandedChapters: Set<string> = new Set<string>();
  @Event onChapterToggle: (chapterId: string) => void = () => {};
  @Event onChapterClick: (chapter: BookChapterNode) => void = () => {};

  build() {
    Column() {
      ForEach(this.nodes, (node: BookChapterNode) => {
        this.CatalogNode(node, 0)
      }, (node: BookChapterNode) => node.章节标识)
    }
    .width('100%')
  }

  @Builder
  CatalogNode(node: BookChapterNode, depth: number) {
    Column() {
      Row() {
        if (node.子章节.length > 0) {
          Text(this.expandedChapters.has(node.章节标识) ? '▼' : '▶')
            .fontSize(12)
            .width(24)
            .textAlign(TextAlign.Center)
        } else {
          Text('•')
            .fontSize(12)
            .width(24)
            .textAlign(TextAlign.Center)
        }
        Text(node.章节标题)
          .fontSize(14)
          .fontColor($r('app.color.text_primary'))
          .margin({ left: 8 })
      }
      .width('100%')
      .height(40)
      .padding({ left: 12 + depth * 24 })
      .onClick(() => {
        if (node.子章节.length > 0) {
          this.onChapterToggle(node.章节标识);
        } else {
          this.onChapterClick(node);
        }
      })

      if (this.expandedChapters.has(node.章节标识)) {
        ForEach(node.子章节, (child: BookChapterNode) => {
          this.CatalogNode(child, depth + 1)
        }, (child: BookChapterNode) => child.章节标识)
      }
    }
    .width('100%')
  }
}