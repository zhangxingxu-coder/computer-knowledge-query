/**
 * 统一错误类型
 * 对应 design.md §7.3.3 网络层统一行为状态码表
 */
import { Logger } from '../utils/Logger';

export enum ErrorType {
  /** 200 正常 */
  SUCCESS = 'SUCCESS',
  /** 400 字段校验错误 */
  VALIDATION = 'VALIDATION',
  /** 401 未认证 */
  AUTHENTICATION = 'AUTHENTICATION',
  /** 403 无权限 */
  AUTHORIZATION = 'AUTHORIZATION',
  /** 404 资源不存在 */
  NOT_FOUND = 'NOT_FOUND',
  /** 429 限流 */
  RATE_LIMIT = 'RATE_LIMIT',
  /** 500/502/503 服务端错误 */
  SERVER = 'SERVER',
  /** 网络异常 */
  NETWORK = 'NETWORK',
  /** 未知错误 */
  UNKNOWN = 'UNKNOWN'
}

/**
 * 统一异常
 */
export class AppError extends Error {
  type: ErrorType;
  statusCode: number;
  code: string;

  constructor(type: ErrorType, message: string, statusCode: number, code: string = '') {
    super(message);
    this.name = 'AppError';
    this.type = type;
    this.statusCode = statusCode;
    this.code = code;
  }
}

/**
 * 错误处理器
 * 映射 HTTP 状态码 → 异常类型与用户提示（design.md §7.3.3）
 *
 * 安全约束（S.API.02）：后端 message 不直接作为用户提示，
 * 仅记录日志用于调试；用户端展示预定义通用消息，避免泄露后端内部信息（CWE-209）。
 */
export class ErrorHandler {
  /**
   * 根据 HTTP 状态码和响应体构建 AppError
   * 后端 message 仅记录日志，用户提示使用预定义通用消息。
   */
  static handle(statusCode: number, body: string): AppError {
    // 尝试解析后端统一错误结构 { code, message, details }
    // 后端 message 仅记录日志，不作为用户提示（S.API.02）
    let code: string = '';
    let backendMessage: string = '';
    try {
      const obj: Record<string, Object> = JSON.parse(body) as Record<string, Object>;
      if (typeof obj['code'] === 'string') {
        code = obj['code'] as string;
      }
      if (typeof obj['message'] === 'string') {
        backendMessage = obj['message'] as string;
      }
    } catch (e) {
      // 非 JSON 响应体，使用默认消息
    }
    // 后端 message 仅记录日志，不展示给用户（CWE-209 防护）
    if (backendMessage.length > 0) {
      Logger.error('ErrorHandler', `后端错误响应 [code=${code}]: ${backendMessage}`);
    }

    switch (statusCode) {
      case 400:
        return new AppError(ErrorType.VALIDATION,
          '字段校验错误', 400, code);
      case 401:
        // MFR-05.3: 401 清除 Token 跳转登录
        return new AppError(ErrorType.AUTHENTICATION,
          '请先登录', 401, code);
      case 403:
        return new AppError(ErrorType.AUTHORIZATION,
          '无权限访问', 403, code);
      case 404:
        return new AppError(ErrorType.NOT_FOUND,
          '资源不存在', 404, code);
      case 429:
        return new AppError(ErrorType.RATE_LIMIT, '请求过于频繁', 429, code);
      case 500:
      case 502:
      case 503:
        return new AppError(ErrorType.SERVER, '系统繁忙，请稍后重试', statusCode, code);
      default:
        return new AppError(ErrorType.UNKNOWN,
          '未知错误', statusCode, code);
    }
  }

  /**
   * 处理网络异常
   */
  static handleNetwork(message: string): AppError {
    return new AppError(ErrorType.NETWORK, '网络连接失败，请检查网络', 0, 'NETWORK_ERROR');
  }
}