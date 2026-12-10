/**
 * HTML 处理工具
 * 安全 HTML 渲染，过滤脚本防 XSS（NFR-03.3 补充安全措施）
 */
export class HtmlUtil {
  /**
   * 净化 HTML：移除脚本标签、事件属性、危险协议
   */
  static sanitize(html: string): string {
    let result: string = html;
    // 移除 script 标签及内容
    result = result.replace(/<script[^>]*>[\s\S]*?<\/script>/gi, '');
    // 移除 on* 事件属性
    result = result.replace(/on\w+\s*=\s*"[^"]*"/gi, '');
    result = result.replace(/on\w+\s*=\s*'[^']*'/gi, '');
    // 移除 javascript: 协议
    result = result.replace(/javascript:/gi, '');
    // 移除 iframe 标签
    result = result.replace(/<iframe[^>]*>[\s\S]*?<\/iframe>/gi, '');
    return result;
  }

  /**
   * 提取纯文本（去除所有 HTML 标签）
   */
  static toPlainText(html: string): string {
    let result: string = html.replace(/<[^>]*>/g, '');
    result = result.replace(/&nbsp;/g, ' ');
    result = result.replace(/&amp;/g, '&');
    result = result.replace(/&lt;/g, '<');
    result = result.replace(/&gt;/g, '>');
    return result;
  }

  /**
   * 高亮关键词（返回安全 HTML）
   */
  static highlight(html: string, keyword: string): string {
    if (keyword.length === 0) {
      return html;
    }
    const plainText: string = HtmlUtil.toPlainText(html);
    const lowerText: string = plainText.toLowerCase();
    const lowerKeyword: string = keyword.toLowerCase();
    let result: string = '';
    let remaining: string = plainText;
    while (remaining.length > 0) {
      const idx: number = remaining.toLowerCase().indexOf(lowerKeyword);
      if (idx < 0) {
        result += remaining;
        break;
      }
      result += remaining.substring(0, idx);
      result += `<mark>${remaining.substring(idx, idx + keyword.length)}</mark>`;
      remaining = remaining.substring(idx + keyword.length);
    }
    return result;
  }
}