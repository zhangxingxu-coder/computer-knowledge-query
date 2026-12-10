@ComponentV2
export struct HighlightText {
  @Param text: string = '';
  @Param keyword: string = '';

  build() {
    Text() {
      if (this.keyword.length === 0) {
        Span(this.text)
      } else {
        // 按关键词分割文本，高亮匹配部分
        ForEach(HighlightText.splitText(this.text, this.keyword), (part: HighlightPart, index: number) => {
          if (part.isMatch) {
            Span(part.text)
              .backgroundColor($r('app.color.highlight_color'))
          } else {
            Span(part.text)
          }
        }, (part: HighlightPart, index: number) => `${index}`)
      }
    }
  }

  private static splitText(text: string, keyword: string): HighlightPart[] {
    const parts: HighlightPart[] = [];
    if (keyword.length === 0) {
      parts.push({ text: text, isMatch: false });
      return parts;
    }
    let remaining: string = text;
    const lowerKeyword: string = keyword.toLowerCase();
    while (remaining.length > 0) {
      const lowerText: string = remaining.toLowerCase();
      const idx: number = lowerText.indexOf(lowerKeyword);
      if (idx < 0) {
        parts.push({ text: remaining, isMatch: false });
        break;
      }
      if (idx > 0) {
        parts.push({ text: remaining.substring(0, idx), isMatch: false });
      }
      parts.push({ text: remaining.substring(idx, idx + keyword.length), isMatch: true });
      remaining = remaining.substring(idx + keyword.length);
    }
    return parts;
  }
}

interface HighlightPart {
  text: string;
  isMatch: boolean;
}