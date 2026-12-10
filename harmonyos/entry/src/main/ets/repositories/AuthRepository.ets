import { HttpClientService } from '../services/HttpClientService';
import { ApiPath } from '../utils/ApiConfig';
import { LoginRequest, LoginResponse } from '../models/LoginResponse';
import { SessionDTO, SuccessResponse } from '../models/SessionDTO';
import { TokenManager } from '../services/TokenManager';
import { Logger } from '../utils/Logger';

const MODULE: string = 'AuthRepository';

/**
 * 认证 Repository
 * 封装 API-17~API-19 调用 + Token Keystore 读写（MFR-05.2）
 * 401 拦截清除 Token 跳转登录（MFR-05.3）
 * 应用启动 API-19 会话校验
 */
export class AuthRepository {
  /**
   * API-17: 用户登录
   * POST /api/v1/auth/login { 账号, 密码 }
   */
  static async login(username: string, password: string): Promise<LoginResponse> {
    const request: LoginRequest = { username: username, password: password };
    const response: LoginResponse = await HttpClientService.post<LoginResponse>(ApiPath.AUTH_LOGIN, request);
    // Token 安全存储（MFR-05.2）
    await TokenManager.saveToken(response.token, response.用户标识, response.角色);
    return response;
  }

  /**
   * API-18: 用户退出
   * POST /api/v1/auth/logout
   */
  static async logout(): Promise<SuccessResponse> {
    const response: SuccessResponse = await HttpClientService.post<SuccessResponse>(ApiPath.AUTH_LOGOUT, new Object(), true);
    await TokenManager.clearSession();
    return response;
  }

  /**
   * API-19: 会话状态
   * GET /api/v1/auth/session
   */
  static async getSession(): Promise<SessionDTO> {
    try {
      return await HttpClientService.get<SessionDTO>(ApiPath.AUTH_SESSION);
    } catch (err) {
      Logger.warn(MODULE, `Session check failed: ${(err as Error).message}`);
      return { 用户标识: '', 角色: '', 状态: 'offline' };
    }
  }

  /**
   * 生物识别登录后自动调用 API-17（MFR-05.1）
   */
  static async biometricLogin(username: string, password: string): Promise<LoginResponse> {
    return await AuthRepository.login(username, password);
  }

  /**
   * 401 自动登出（MFR-05.3）
   */
  static async handle401(): Promise<void> {
    await TokenManager.clearSession();
    Logger.info(MODULE, '401 handled, session cleared');
  }
}