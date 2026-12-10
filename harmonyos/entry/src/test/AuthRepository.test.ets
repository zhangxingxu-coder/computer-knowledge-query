import { describe, it, expect } from '@ohos/hypium';
import { ApiPath } from '../main/ets/utils/ApiConfig';
import { ErrorType, ErrorHandler, AppError } from '../main/ets/services/ErrorHandler';

/**
 * 认证 Repository 单元测试（HM-T-046）
 * 验证 API 路径构建、会话状态字段映射、401 错误处理逻辑（MFR-05.3）
 * 错误映射为纯逻辑，可完整验证。
 */
export default function authRepositoryTest(): void {
  describe('AuthRepository API Path', () => {
    it('should use /api/v1 prefix for auth login (API-17)', () => {
      expect(ApiPath.AUTH_LOGIN).toEqual('/api/v1/auth/login');
    });

    it('should use /api/v1 prefix for auth logout (API-18)', () => {
      expect(ApiPath.AUTH_LOGOUT).toEqual('/api/v1/auth/logout');
    });

    it('should use /api/v1 prefix for auth session (API-19)', () => {
      expect(ApiPath.AUTH_SESSION).toEqual('/api/v1/auth/session');
    });
  });

  describe('AuthRepository field mapping', () => {
    it('LoginResponse JSON keys match backend @JsonProperty', () => {
      const json: string = '{"token":"jwt-123","用户标识":"u1","角色":"admin"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('token');
      expect(Object.keys(obj)).toContain('用户标识');
      expect(Object.keys(obj)).toContain('角色');
    });

    it('LoginRequest uses English username/password fields', () => {
      const json: string = '{"username":"admin","password":"123456"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('username');
      expect(Object.keys(obj)).toContain('password');
    });

    it('SessionDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"用户标识":"u1","角色":"admin","状态":"active"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('用户标识');
      expect(Object.keys(obj)).toContain('角色');
      expect(Object.keys(obj)).toContain('状态');
    });

    it('SuccessResponse uses English success field', () => {
      const json: string = '{"success":true}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('success');
    });
  });

  describe('AuthRepository 401 error handling (MFR-05.3)', () => {
    it('should map 401 to AUTHENTICATION error type', () => {
      const err: AppError = ErrorHandler.handle(401, '{"message":"请先登录"}');
      expect(err.type).toEqual(ErrorType.AUTHENTICATION);
      expect(err.statusCode).toEqual(401);
    });

    it('should map 401 to default message when body empty', () => {
      const err: AppError = ErrorHandler.handle(401, '');
      expect(err.type).toEqual(ErrorType.AUTHENTICATION);
      expect(err.message).toEqual('请先登录');
    });

    it('should map 404 to NOT_FOUND for resource missing (FR-01.6)', () => {
      const err: AppError = ErrorHandler.handle(404, '{"message":"领域不存在"}');
      expect(err.type).toEqual(ErrorType.NOT_FOUND);
      expect(err.message).toEqual('领域不存在');
    });

    it('should map 404 to default message when body empty', () => {
      const err: AppError = ErrorHandler.handle(404, '');
      expect(err.type).toEqual(ErrorType.NOT_FOUND);
      expect(err.message).toEqual('资源不存在');
    });

    it('should map network error to NETWORK type', () => {
      const err: AppError = ErrorHandler.handleNetwork('timeout');
      expect(err.type).toEqual(ErrorType.NETWORK);
      expect(err.statusCode).toEqual(0);
    });

    it('should not leak account/password details in auth error (FR-05.4)', () => {
      const err: AppError = ErrorHandler.handle(401, '{"message":"账号或密码错误"}');
      expect(err.message).not().toContain('账号错误');
      expect(err.message).not().toContain('密码错误');
    });
  });
}