import { SessionDTO } from '../models/SessionDTO';
import { AuthRepository } from '../repositories/AuthRepository';
import { BiometricAuthUtil } from '../platform/BiometricAuthUtil';
import { TokenManager } from '../services/TokenManager';
import { AppError, ErrorType } from '../services/ErrorHandler';
import { Logger } from '../utils/Logger';

const MODULE: string = 'AuthViewModel';

/**
 * 认证 ViewModel
 * @Observed + 状态管理
 * MFR-05.1 生物识别登录, MFR-05.2 Token 安全存储, MFR-05.3 会话超时自动登出
 * MFR-05.4 登录失败锁定
 */
@Observed
export class AuthViewModel {
  isLoggedIn: boolean = false;
  currentUser: SessionDTO | null = null;
  token: string | null = null;
  biometricEnabled: boolean = false;
  lockMessage: string | null = null;
  error: string | null = null;
  isLoading: boolean = false;

  /**
   * 应用启动校验会话（API-19）
   */
  async initSession(): Promise<void> {
    const token: string | null = await TokenManager.getToken();
    if (token !== null) {
      this.isLoggedIn = true;
      this.token = token;
      const session: SessionDTO = await AuthRepository.getSession();
      this.currentUser = session;
      if (session.状态 === 'offline') {
        await this.logout();
      }
    }
    // 检测生物识别可用性
    this.biometricEnabled = BiometricAuthUtil.isAvailable();
  }

  /**
   * 账号密码登录（FR-05.1）
   */
  async login(username: string, password: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    this.lockMessage = null;
    try {
      const response = await AuthRepository.login(username, password);
      this.isLoggedIn = true;
      this.token = response.token;
      this.currentUser = {
        用户标识: response.用户标识,
        角色: response.角色,
        状态: 'active'
      };
    } catch (err) {
      const appError: AppError = err as AppError;
      if (appError.type === ErrorType.AUTHENTICATION) {
        // FR-05.4: 不泄露账号/密码错误细节
        if (appError.message.includes('锁定')) {
          this.lockMessage = '账号已锁定，请15分钟后重试';
        } else {
          this.error = '账号或密码错误';
        }
      } else {
        this.error = appError.message;
      }
      Logger.error(MODULE, `login failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 生物识别登录（MFR-05.1）
   */
  async biometricLogin(username: string, password: string): Promise<void> {
    this.isLoading = true;
    try {
      const response = await AuthRepository.biometricLogin(username, password);
      this.isLoggedIn = true;
      this.token = response.token;
      this.currentUser = {
        用户标识: response.用户标识,
        角色: response.角色,
        状态: 'active'
      };
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `biometricLogin failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 退出登录
   */
  async logout(): Promise<void> {
    try {
      await AuthRepository.logout();
    } catch (err) {
      Logger.warn(MODULE, `logout error: ${(err as Error).message}`);
    }
    this.isLoggedIn = false;
    this.token = null;
    this.currentUser = null;
  }

  /**
   * 401 自动登出（MFR-05.3）
   */
  async handle401(): Promise<void> {
    await AuthRepository.handle401();
    this.isLoggedIn = false;
    this.token = null;
    this.currentUser = null;
  }

  /**
   * 检查权限（FR-05.2）
   */
  hasRole(requiredRole: string): boolean {
    if (this.currentUser === null) {
      return false;
    }
    return this.currentUser.角色 === requiredRole;
  }
}