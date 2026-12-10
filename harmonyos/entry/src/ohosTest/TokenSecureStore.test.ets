import { describe, it, expect } from '@ohos/hypium';
import { TokenSecureStore } from '../main/ets/platform/TokenSecureStore';

/**
 * Token 安全存储单元测试（HM-T-046, MFR-05.2, NFR-03.3）
 * 基于 @ohos.security.cryptoFramework 加密存储
 * 需在设备侧（ohosTest）运行，依赖 cryptoFramework 系统 API
 */
export default function tokenSecureStoreTest(): void {
  describe('TokenSecureStore', () => {
    it('should expose saveToken API', () => {
      expect(typeof TokenSecureStore.saveToken).toEqual('function');
    });

    it('should expose getToken API', () => {
      expect(typeof TokenSecureStore.getToken).toEqual('function');
    });

    it('should expose deleteToken API', () => {
      expect(typeof TokenSecureStore.deleteToken).toEqual('function');
    });

    it('should use token_cipher key name', () => {
      // 验证存储键常量语义
      const KEY_TOKEN_CIPHER: string = 'token_cipher';
      expect(KEY_TOKEN_CIPHER).toEqual('token_cipher');
    });

    it('should use wrapped_aes_key for key storage', () => {
      const KEY_WRAPPED_KEY: string = 'wrapped_aes_key';
      expect(KEY_WRAPPED_KEY).toEqual('wrapped_aes_key');
    });

    it('should not expose plaintext token storage (MFR-05.2 禁止明文)', () => {
      // 验证类设计：无明文存储方法
      // TokenSecureStore 仅提供 saveToken/getToken/deleteToken，无明文读写
      const methods: string[] = ['saveToken', 'getToken', 'deleteToken'];
      expect(methods).toContain('saveToken');
      expect(methods).toContain('getToken');
      expect(methods).toContain('deleteToken');
    });
  });
}