import { Logger } from './Logger';

const MODULE: string = 'MetricsUtil';

/**
 * 监控指标工具
 * 冷启动时间/页面切换时间/接口响应时间/错误率（NFR-05.4）
 */
export class MetricsUtil {
  private static coldStartStart: number = 0;
  private static pageSwitchStart: number = 0;
  private static apiStart: Map<string, number> = new Map<string, number>();

  /**
   * 冷启动开始计时
   */
  static coldStartBegin(): void {
    MetricsUtil.coldStartStart = Date.now();
  }

  /**
   * 冷启动结束计时
   */
  static coldStartEnd(): void {
    const duration: number = Date.now() - MetricsUtil.coldStartStart;
    Logger.info(MODULE, `Cold start: ${duration}ms`);
  }

  /**
   * 页面切换开始计时
   */
  static pageSwitchBegin(): void {
    MetricsUtil.pageSwitchStart = Date.now();
  }

  /**
   * 页面切换结束计时
   */
  static pageSwitchEnd(): void {
    const duration: number = Date.now() - MetricsUtil.pageSwitchStart;
    Logger.info(MODULE, `Page switch: ${duration}ms`);
  }

  /**
   * API 请求开始计时
   */
  static apiBegin(requestId: string): void {
    MetricsUtil.apiStart.set(requestId, Date.now());
  }

  /**
   * API 请求结束计时
   */
  static apiEnd(requestId: string): void {
    const start: number | undefined = MetricsUtil.apiStart.get(requestId);
    if (start !== undefined) {
      const duration: number = Date.now() - start;
      Logger.info(MODULE, `API ${requestId}: ${duration}ms`);
      MetricsUtil.apiStart.delete(requestId);
    }
  }

  /**
   * 记录错误率
   */
  static recordError(module: string, errorType: string): void {
    Logger.error(MODULE, `Error: module=${module}, type=${errorType}`);
  }
}