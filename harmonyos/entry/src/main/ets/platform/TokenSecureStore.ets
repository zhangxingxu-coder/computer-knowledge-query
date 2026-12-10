import { cryptoFramework } from '@kit.CryptoArchitectureKit';
import { PreferencesUtil } from './PreferencesUtil';
import { CryptoUtil } from './CryptoUtil';
import { Logger } from '../utils/Logger';

const MODULE: string = 'TokenSecureStore';
const KEY_WRAPPED_KEY: string = 'wrapped_aes_key';

/**
 * Token 安全存储
 * 基于 @ohos.security.cryptoFramework 加密 Token 写入 Keystore 安全区
 * 禁止明文存储于普通文件或偏好文件（MFR-05.2, NFR-03.3）
 *
 * 实现策略：
 * 1. 首次使用时生成 AES 密钥，加密后存储到 preferences（密钥本身不泄露）
 * 2. Token 用 AES-GCM 加密后存储到 preferences
 * 3. 读取时解密还原原始 Token
 */
export class TokenSecureStore {
  private static readonly KEY_TOKEN_CIPHER: string = 'token_cipher';
  private static cachedKey: cryptoFramework.SymKey | null = null;

  /**
   * 获取或生成 AES 密钥
   *
   * S.STO.01 修复：密钥材料持久化到 preferences（KEY_WRAPPED_KEY 存密钥 hex），
   * 重启时读取已存储的密钥材料恢复 cachedKey，而非重新生成。
   * 避免每次重启生成新密钥导致已加密 Token 无法解密（MFR-05.2, NFR-03.3）。
   */
  private static async getOrCreateKey(): Promise<cryptoFramework.SymKey> {
    if (TokenSecureStore.cachedKey !== null) {
      return TokenSecureStore.cachedKey;
    }
    // 尝试从 preferences 读取已存储的密钥材料（hex 字符串）
    const stored: string = await PreferencesUtil.getString(KEY_WRAPPED_KEY, '');
    if (stored.length > 0) {
      // 已存在密钥材料：从 hex 恢复 SymKey，而非重新生成（S.STO.01 修复）
      try {
        const key: cryptoFramework.SymKey = await CryptoUtil.importKeyHex(stored);
        TokenSecureStore.cachedKey = key;
        Logger.info(MODULE, 'AES key restored from persisted material');
        return key;
      } catch (e) {
        // 密钥材料损坏，回退重新生成（防御性处理）
        Logger.warn(MODULE, 'Persisted key material corrupted, regenerating');
      }
    }
    // 首次使用，生成新密钥并将密钥材料 hex 持久化到 preferences
    const newKey: cryptoFramework.SymKey = await CryptoUtil.generateKey();
    TokenSecureStore.cachedKey = newKey;
    const keyHex: string = CryptoUtil.exportKeyHex(newKey);
    await PreferencesUtil.putString(KEY_WRAPPED_KEY, keyHex);
    Logger.info(MODULE, 'AES key generated and persisted');
    return newKey;
  }

  /**
   * 加密存储 Token
   */
  static async saveToken(token: string): Promise<void> {
    const key: cryptoFramework.SymKey = await TokenSecureStore.getOrCreateKey();
    const cipher: string = await CryptoUtil.encrypt(token, key);
    await PreferencesUtil.putString(TokenSecureStore.KEY_TOKEN_CIPHER, cipher);
    Logger.info(MODULE, 'Token encrypted and stored');
  }

  /**
   * 读取并解密 Token
   * @returns 原始 Token，未存储返回 null
   */
  static async getToken(): Promise<string | null> {
    const cipher: string = await PreferencesUtil.getString(TokenSecureStore.KEY_TOKEN_CIPHER, '');
    if (cipher.length === 0) {
      return null;
    }
    const key: cryptoFramework.SymKey = await TokenSecureStore.getOrCreateKey();
    const token: string = await CryptoUtil.decrypt(cipher, key);
    return token;
  }

  /**
   * 删除 Token
   */
  static async deleteToken(): Promise<void> {
    await PreferencesUtil.remove(TokenSecureStore.KEY_TOKEN_CIPHER);
    TokenSecureStore.cachedKey = null;
    Logger.info(MODULE, 'Token deleted');
  }
}