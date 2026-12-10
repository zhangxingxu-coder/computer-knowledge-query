import { PreferencesUtil } from '../platform/PreferencesUtil';
import { Logger } from '../utils/Logger';
import { TokenSecureStore } from '../platform/TokenSecureStore';

const MODULE: string = 'TokenManager';

/**
 * Token 管理器
 * 维护登录态、Token 注入、401 清除
 * Token 存储于 Keystore 安全区（MFR-05.2），禁止明文存储
 */
export class TokenManager {
  private static readonly KEY_TOKEN: string = 'auth_token';
  private static readonly KEY_USER_ID: string = 'auth_user_id';
  private static readonly KEY_ROLE: string = 'auth_role';
  private static token: string | null = null;
  private static userId: string | null = null;
  private static role: string | null = null;

  /**
   * 登录成功后保存 Token（加密存储到 Keystore）
   */
  static async saveToken(token: string, userId: string, role: string): Promise<void> {
    await TokenSecureStore.saveToken(token);
    await PreferencesUtil.putString(TokenManager.KEY_USER_ID, userId);
    await PreferencesUtil.putString(TokenManager.KEY_ROLE, role);
    TokenManager.token = token;
    TokenManager.userId = userId;
    TokenManager.role = role;
    Logger.info(MODULE, 'Token saved to Keystore', userId);
  }

  /**
   * 获取 Token（内存优先，未加载时从 Keystore 读取）
   */
  static async getToken(): Promise<string | null> {
    if (TokenManager.token !== null) {
      return TokenManager.token;
    }
    const token: string | null = await TokenSecureStore.getToken();
    TokenManager.token = token;
    return token;
  }

  /**
   * 获取当前用户标识
   */
  static async getUserId(): Promise<string | null> {
    if (TokenManager.userId !== null) {
      return TokenManager.userId;
    }
    const uid: string | null = await PreferencesUtil.getString(TokenManager.KEY_USER_ID, '');
    TokenManager.userId = uid.length > 0 ? uid : null;
    return TokenManager.userId;
  }

  /**
   * 获取当前用户角色
   */
  static async getRole(): Promise<string | null> {
    if (TokenManager.role !== null) {
      return TokenManager.role;
    }
    const r: string | null = await PreferencesUtil.getString(TokenManager.KEY_ROLE, '');
    TokenManager.role = r.length > 0 ? r : null;
    return TokenManager.role;
  }

  /**
   * 构建 Authorization 请求头
   */
  static async buildAuthHeader(): Promise<Record<string, string>> {
    const header: Record<string, string> = {
      'Content-Type': 'application/json'
    };
    const token: string | null = await TokenManager.getToken();
    if (token !== null) {
      header['Authorization'] = `Bearer ${token}`;
    }
    return header;
  }

  /**
   * 401 清除本地 Token 与会话状态（MFR-05.3）
   */
  static async clearSession(): Promise<void> {
    await TokenSecureStore.deleteToken();
    await PreferencesUtil.remove(TokenManager.KEY_USER_ID);
    await PreferencesUtil.remove(TokenManager.KEY_ROLE);
    TokenManager.token = null;
    TokenManager.userId = null;
    TokenManager.role = null;
    Logger.info(MODULE, 'Session cleared (401 logout)');
  }

  /**
   * 是否已登录
   */
  static async isLoggedIn(): Promise<boolean> {
    const token: string | null = await TokenManager.getToken();
    return token !== null;
  }
}