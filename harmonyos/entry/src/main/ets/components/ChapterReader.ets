/**
 * 章节阅读器组件
 * 渲染章节正文 HTML（安全 HTML 渲染，过滤脚本防 XSS），字号档位驱动正文渲染（FR-03.3/6）
 */
@ComponentV2
export struct ChapterReader {
  @Param contentHtml: string = '';
  @Param highlightFragments: string[] = [];
  @Param keyword: string = '';
  @Param fontSizeLevel: string = 'medium';

  build() {
    Scroll() {
      Column() {
        // 高亮片段展示
        ForEach(this.highlightFragments, (fragment: string, index: number) => {
          Text(fragment)
            .fontSize(this.getFontSize())
            .fontColor($r('app.color.text_primary'))
            .backgroundColor($r('app.color.highlight_color'))
            .padding(8)
            .margin({ bottom: 8 })
            .width('100%')
        }, (fragment: string, index: number) => `${index}`)

        // 正文内容（安全渲染：去除脚本标签）
        Text(this.sanitizeHtml(this.contentHtml))
          .fontSize(this.getFontSize())
          .fontColor($r('app.color.text_primary'))
          .lineHeight(this.getFontSize() * 1.8)
          .width('100%')
      }
      .padding(16)
      .width('100%')
    }
    .width('100%')
    .layoutWeight(1)
  }

  private getFontSize(): number {
    switch (this.fontSizeLevel) {
      case 'small': return 14;
      case 'large': return 22;
      default: return 18;
    }
  }

  private sanitizeHtml(html: string): string {
    // 移除 script 标签及内容（防 XSS）
    let result: string = html.replace(/<script[^>]*>[\s\S]*?<\/script>/gi, '');
    result = result.replace(/on\w+\s*=\s*"[^"]*"/gi, '');
    result = result.replace(/javascript:/gi, '');
    return result;
  }
}