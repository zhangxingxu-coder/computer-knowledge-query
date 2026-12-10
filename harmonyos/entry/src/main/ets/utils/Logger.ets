import { hilog } from '@kit.PerformanceAnalysisKit';

const DOMAIN: number = 0x0501;

/**
 * 结构化日志工具
 * 含 requestId、时间、模块、级别、用户标识（NFR-05.3）
 */
export class Logger {
  private static requestId: string = '';

  static setRequestId(id: string): void {
    Logger.requestId = id;
  }

  static genRequestId(): string {
    const now: number = Date.now();
    const rand: number = Math.floor(Math.random() * 10000);
    Logger.requestId = `${now}-${rand}`;
    return Logger.requestId;
  }

  static info(module: string, message: string, userId?: string): void {
    hilog.info(DOMAIN, module, Logger.format(message, userId));
  }

  static warn(module: string, message: string, userId?: string): void {
    hilog.warn(DOMAIN, module, Logger.format(message, userId));
  }

  static error(module: string, message: string, userId?: string): void {
    hilog.error(DOMAIN, module, Logger.format(message, userId));
  }

  static debug(module: string, message: string, userId?: string): void {
    hilog.debug(DOMAIN, module, Logger.format(message, userId));
  }

  private static format(message: string, userId?: string): string {
    const uid: string = userId !== undefined ? userId : '-';
    const rid: string = Logger.requestId !== '' ? Logger.requestId : '-';
    return `[rid=${rid}][uid=${uid}] ${message}`;
  }
}