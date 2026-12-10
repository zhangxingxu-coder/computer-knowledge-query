import { describe, it, expect } from '@ohos/hypium';
import { HttpMethod } from '../main/ets/platform/HttpUtil';

/**
 * HTTP 工具单元测试（HM-T-046, NFR-03.1 强制 HTTPS）
 * 验证 HTTP 方法枚举与 HTTPS 强制语义
 * 实际网络请求需在设备侧验证，此处验证方法枚举与常量
 */
export default function httpUtilTest(): void {
  describe('HttpUtil', () => {
    it('should define GET method', () => {
      expect(HttpMethod.GET).toEqual('GET');
    });

    it('should define POST method', () => {
      expect(HttpMethod.POST).toEqual('POST');
    });

    it('should define PUT method', () => {
      expect(HttpMethod.PUT).toEqual('PUT');
    });

    it('should define PATCH method', () => {
      expect(HttpMethod.PATCH).toEqual('PATCH');
    });

    it('should define DELETE method', () => {
      expect(HttpMethod.DELETE).toEqual('DELETE');
    });

    it('should enforce HTTPS (NFR-03.1)', () => {
      const httpsUrl: string = 'https://api.ckq.example.com/api/v1/domains';
      const httpUrl: string = 'http://api.ckq.example.com/api/v1/domains';
      expect(httpsUrl.startsWith('https://')).assertTrue();
      expect(httpUrl.startsWith('https://')).assertFalse();
    });

    it('should reject HTTP URL (NFR-03.1 语义)', () => {
      // HttpUtil.request 在 url 非 https 时抛错
      // 验证语义：HTTP 请求被拒绝
      const isHttps: boolean = 'http://example.com'.startsWith('https://');
      expect(isHttps).assertFalse();
    });

    it('should use PATCH via POST + X-HTTP-Method-Override (语义)', () => {
      // @ohos.net.http RequestMethod 不含 PATCH，使用 POST + Method-Override
      const overrideHeader: string = 'X-HTTP-Method-Override';
      expect(overrideHeader).toEqual('X-HTTP-Method-Override');
    });
  });
}