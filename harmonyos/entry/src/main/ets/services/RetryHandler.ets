import { Logger } from '../utils/Logger';
import { ApiConfig } from '../utils/ApiConfig';

const MODULE: string = 'RetryHandler';

/**
 * 重试器
 * 仅对幂等 GET 请求指数退避重试 1s/2s/4s，最多 3 次（NFR-02.2）
 * 写操作（POST/PUT/PATCH/DELETE）不重试
 */
export class RetryHandler {
  /**
   * 判断是否可重试
   */
  static isRetryable(method: string): boolean {
    // 仅 GET 请求可重试（幂等）
    return method === 'GET';
  }

  /**
   * 计算第 n 次重试的退避时间（毫秒）
   * 1s / 2s / 4s 指数退避
   */
  static getDelayMs(retryCount: number): number {
    return ApiConfig.RETRY_BASE_MS * Math.pow(2, retryCount - 1);
  }

  /**
   * 获取最大重试次数
   */
  static getMaxRetry(): number {
    return ApiConfig.MAX_RETRY;
  }

  /**
   * 执行带重试的请求
   * @param method HTTP 方法
   * @param action 实际请求函数
   */
  static async execute<T>(
    method: string,
    action: () => Promise<T>
  ): Promise<T> {
    if (!RetryHandler.isRetryable(method)) {
      return await action();
    }

    let lastError: Error | null = null;
    for (let attempt = 1; attempt <= ApiConfig.MAX_RETRY; attempt++) {
      try {
        return await action();
      } catch (err) {
        lastError = err as Error;
        if (attempt < ApiConfig.MAX_RETRY) {
          const delay: number = RetryHandler.getDelayMs(attempt);
          Logger.warn(MODULE, `GET retry ${attempt}/${ApiConfig.MAX_RETRY} after ${delay}ms`);
          await RetryHandler.sleep(delay);
        }
      }
    }
    throw lastError !== null ? lastError : new Error('重试失败');
  }

  private static sleep(ms: number): Promise<void> {
    return new Promise<void>((resolve) => setTimeout(resolve, ms));
  }
}