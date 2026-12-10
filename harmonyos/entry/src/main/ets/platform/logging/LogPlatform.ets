import { hilog } from '@kit.PerformanceAnalysisKit';
import { Logger } from '../../utils/Logger';

const DOMAIN: number = 0x0502;

/**
 * 结构化日志平台封装
 * 含 requestId、时间、模块、级别、用户标识（NFR-05.3）
 */
export class LogPlatform {
  static info(module: string, message: string, userId: string = ''): void {
    hilog.info(DOMAIN, module, LogPlatform.format(message, userId));
  }

  static warn(module: string, message: string, userId: string = ''): void {
    hilog.warn(DOMAIN, module, LogPlatform.format(message, userId));
  }

  static error(module: string, message: string, userId: string = ''): void {
    hilog.error(DOMAIN, module, LogPlatform.format(message, userId));
  }

  static debug(module: string, message: string, userId: string = ''): void {
    hilog.debug(DOMAIN, module, LogPlatform.format(message, userId));
  }

  private static format(message: string, userId: string): string {
    const uid: string = userId.length > 0 ? userId : '-';
    const rid: string = '';
    return `[rid=${rid}][uid=${uid}] ${message}`;
  }
}