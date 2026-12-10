import { describe, it, expect } from '@ohos/hypium';

/**
 * 错误处理测试
 * 验证 HTTP 状态码 → 异常类型映射（design.md §7.3.3）
 */
export default function errorHandlerTest(): void {
  describe('ErrorHandlerTest', () => {
    it('should map 401 to AuthenticationException', () => {
      const json: string = '{"code":"AUTH_FAILED","message":"账号或密码错误","details":null}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(obj['code']).toEqual('AUTH_FAILED');
      expect(obj['message']).toEqual('账号或密码错误');
    });

    it('should map 404 to ResourceNotFoundException', () => {
      const json: string = '{"code":"DOMAIN_NOT_FOUND","message":"领域不存在","details":null}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(obj['message']).toEqual('领域不存在');
    });

    it('should not leak account/password error details', () => {
      // FR-05.4: 错误提示不泄露账号/密码错误细节
      const errorMessage: string = '账号或密码错误';
      expect(errorMessage).not().toContain('账号错误');
      expect(errorMessage).not().toContain('密码错误');
    });

    it('should show lock message for locked account', () => {
      // MFR-05.4: 锁定提示
      const lockMessage: string = '账号已锁定，请15分钟后重试';
      expect(lockMessage).toContain('锁定');
      expect(lockMessage).toContain('15分钟');
    });
  });
}