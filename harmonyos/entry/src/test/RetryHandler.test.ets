import { describe, it, expect } from '@ohos/hypium';
import { RetryHandler } from '../main/ets/services/RetryHandler';
import { ApiConfig } from '../main/ets/utils/ApiConfig';

/**
 * 重试器单元测试（HM-T-046）
 * 验证指数退避重试策略（NFR-02.2）
 * 纯逻辑方法：isRetryable、getDelayMs、getMaxRetry
 */
export default function retryHandlerTest(): void {
  describe('RetryHandler', () => {
    it('should retry only GET requests (NFR-02.2 幂等)', () => {
      expect(RetryHandler.isRetryable('GET')).assertTrue();
    });

    it('should not retry POST requests (NFR-02.2 写操作不重试)', () => {
      expect(RetryHandler.isRetryable('POST')).assertFalse();
    });

    it('should not retry PUT requests (NFR-02.2 写操作不重试)', () => {
      expect(RetryHandler.isRetryable('PUT')).assertFalse();
    });

    it('should not retry PATCH requests (NFR-02.2 写操作不重试)', () => {
      expect(RetryHandler.isRetryable('PATCH')).assertFalse();
    });

    it('should not retry DELETE requests (NFR-02.2 写操作不重试)', () => {
      expect(RetryHandler.isRetryable('DELETE')).assertFalse();
    });

    it('should not retry empty method string', () => {
      expect(RetryHandler.isRetryable('')).assertFalse();
    });

    it('should compute delay for retry 1 as 1s (NFR-02.2 1s/2s/4s)', () => {
      expect(RetryHandler.getDelayMs(1)).toEqual(1000);
    });

    it('should compute delay for retry 2 as 2s (NFR-02.2 指数退避)', () => {
      expect(RetryHandler.getDelayMs(2)).toEqual(2000);
    });

    it('should compute delay for retry 3 as 4s (NFR-02.2 指数退避)', () => {
      expect(RetryHandler.getDelayMs(3)).toEqual(4000);
    });

    it('should compute delay for retry 4 as 8s', () => {
      expect(RetryHandler.getDelayMs(4)).toEqual(8000);
    });

    it('should return max retry 3 (NFR-02.2 最多 3 次)', () => {
      expect(RetryHandler.getMaxRetry()).toEqual(3);
      expect(RetryHandler.getMaxRetry()).toEqual(ApiConfig.MAX_RETRY);
    });

    it('should match ApiConfig RETRY_BASE_MS for delay base', () => {
      expect(RetryHandler.getDelayMs(1)).toEqual(ApiConfig.RETRY_BASE_MS);
    });
  });
}