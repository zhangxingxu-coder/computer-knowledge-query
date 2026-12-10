/**
 * 响应式布局工具
 * 屏幕适配响应式布局 + 断点 + vp 单位（NFR-04.3）
 * 手机（<600vp）、折叠屏展开（600-840vp）、平板（>840vp）
 */
export class ResponsiveUtil {
  /**
   * 获取断点类型
   */
  static getBreakpoint(widthVp: number): string {
    if (widthVp < 600) {
      return 'phone';
    } else if (widthVp < 840) {
      return 'foldable';
    } else {
      return 'tablet';
    }
  }

  /**
   * 获取列数（响应式 Grid）
   */
  static getColumns(widthVp: number): number {
    const breakpoint: string = ResponsiveUtil.getBreakpoint(widthVp);
    switch (breakpoint) {
      case 'phone': return 2;
      case 'foldable': return 3;
      case 'tablet': return 4;
      default: return 2;
    }
  }
}