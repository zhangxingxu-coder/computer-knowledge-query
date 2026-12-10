import { HttpUtil, HttpMethod, HttpResult } from '../platform/HttpUtil';
import { ErrorHandler, AppError, ErrorType } from './ErrorHandler';
import { RetryHandler } from './RetryHandler';
import { TokenManager } from './TokenManager';
import { Logger } from '../utils/Logger';
import { ApiConfig } from '../utils/ApiConfig';
import { RouterUtil, RouteName } from '../router/RouterConfig';

const MODULE: string = 'HttpClientService';

/**
 * HTTP 客户端服务
 * 统一请求/响应解析、Token 注入、错误处理、重试
 * 泛型约束，禁止 any（NFR-03.2 类型安全）
 */
export class HttpClientService {
  /**
   * 发送 GET 请求并解析为指定类型
   */
  static async get<T>(path: string, query: string = '', needAuth: boolean = false): Promise<T> {
    return HttpClientService.request<T>(HttpMethod.GET, path, '', query, needAuth);
  }

  /**
   * 发送 POST 请求
   */
  static async post<T>(path: string, body: Object = new Object(), needAuth: boolean = false): Promise<T> {
    return HttpClientService.request<T>(HttpMethod.POST, path, JSON.stringify(body), '', needAuth);
  }

  /**
   * 发送 PUT 请求
   */
  static async put<T>(path: string, body: Object = new Object(), needAuth: boolean = false): Promise<T> {
    return HttpClientService.request<T>(HttpMethod.PUT, path, JSON.stringify(body), '', needAuth);
  }

  /**
   * 发送 PATCH 请求
   */
  static async patch<T>(path: string, body: Object = new Object(), needAuth: boolean = false): Promise<T> {
    return HttpClientService.request<T>(HttpMethod.PATCH, path, JSON.stringify(body), '', needAuth);
  }

  /**
   * 统一请求方法
   */
  static async request<T>(
    method: HttpMethod,
    path: string,
    body: string = '',
    query: string = '',
    needAuth: boolean = false
  ): Promise<T> {
    const url: string = ApiConfig.BASE_URL + path + query;
    const headers: Record<string, string> = needAuth
      ? await TokenManager.buildAuthHeader()
      : { 'Content-Type': 'application/json' };

    const action: () => Promise<HttpResult> = async (): Promise<HttpResult> => {
      return await HttpUtil.request(url, method, body, headers);
    };

    // 仅 GET 请求重试
    const result: HttpResult = await RetryHandler.execute<HttpResult>(method.toString(), action);
    return HttpClientService.parseResponse<T>(result);
  }

  /**
   * 解析响应
   */
  private static parseResponse<T>(result: HttpResult): T {
    const statusCode: number = result.statusCode;
    if (statusCode >= 200 && statusCode < 300) {
      if (result.body.length === 0) {
        // 空响应体：禁止 {} as T 强制转换（design.md §7.4.2 类型安全），抛出 AppError
        throw new AppError(ErrorType.UNKNOWN, '空响应体', statusCode, 'EMPTY_BODY');
      }
      try {
        return JSON.parse(result.body) as T;
      } catch (e) {
        throw ErrorHandler.handle(statusCode, result.body);
      }
    }
    // 401 特殊处理：清除 Token 并跳转登录页（MFR-05.3 会话超时自动登出）
    if (statusCode === 401) {
      TokenManager.clearSession();
      RouterUtil.replace(RouteName.LOGIN);
    }
    throw ErrorHandler.handle(statusCode, result.body);
  }

  /**
   * 发送网络异常兜底请求（不抛异常，返回 null）
   * 用于离线缓存兜底场景
   */
  static async requestOrNull<T>(
    method: HttpMethod,
    path: string,
    body: string = '',
    query: string = '',
    needAuth: boolean = false
  ): Promise<T | null> {
    try {
      return await HttpClientService.request<T>(method, path, body, query, needAuth);
    } catch (err) {
      const appError: AppError = err as AppError;
      if (appError.type === ErrorType.NETWORK) {
        Logger.warn(MODULE, 'Network error, fallback to cache');
        return null;
      }
      throw err as Error;
    }
  }
}