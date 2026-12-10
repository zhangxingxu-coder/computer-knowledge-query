import { http } from '@kit.NetworkKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { Logger } from '../utils/Logger';
import { ApiConfig } from '../utils/ApiConfig';

const MODULE: string = 'HttpUtil';

/**
 * HTTP 请求方法枚举
 */
export enum HttpMethod {
  GET = 'GET',
  POST = 'POST',
  PUT = 'PUT',
  PATCH = 'PATCH',
  DELETE = 'DELETE'
}

/**
 * HTTP 响应结果
 */
export interface HttpResult {
  statusCode: number;
  body: string;
  header: Record<string, string>;
}

/**
 * 平台层 HTTP 封装
 * 基于 @ohos.net.http 的 http.createHttp()
 * 强制 HTTPS（NFR-03.1），连接超时 10s、读取超时 30s（NFR-01.5）
 * SSL 证书校验使用系统默认校验（NFR-03.2）
 *
 * 说明：@ohos.net.http 的 RequestMethod 枚举不含 PATCH，
 * 但底层支持直接传字符串 'PATCH' 作为 method（通过类型断言）。
 * 不再使用 POST + X-HTTP-Method-Override 头模拟 PATCH，
 * 以匹配后端 Spring Boot 3 的 @PatchMapping 注解（后端零改动约束 CO-M03）。
 */
export class HttpUtil {
  /**
   * 发送 HTTP 请求
   * @param url 完整 URL（必须为 https）
   * @param method HTTP 方法
   * @param body 请求体（JSON 字符串）
   * @param headers 请求头
   */
  static async request(
    url: string,
    method: HttpMethod = HttpMethod.GET,
    body: string = '',
    headers: Record<string, string> = {}
  ): Promise<HttpResult> {
    // 强制 HTTPS（NFR-03.1）：拒绝 HTTP 请求
    if (!url.startsWith('https://')) {
      Logger.error(MODULE, `HTTP request rejected (HTTPS required): ${url}`);
      throw new Error('HTTPS_REQUIRED: 仅允许 HTTPS 请求');
    }

    const httpRequest: http.HttpRequest = http.createHttp();
    try {
      // @ohos.net.http 的 RequestMethod 枚举不含 PATCH，
      // 但底层支持直接传字符串 'PATCH'，通过类型断言传入，
      // 直接发送真正的 PATCH 方法以匹配后端 @PatchMapping。
      const requestMethod: http.RequestMethod =
        method === HttpMethod.PATCH
          ? ('PATCH' as http.RequestMethod)
          : HttpUtil.toHttpMethod(method);

      const options: http.HttpRequestOptions = {
        method: requestMethod,
        header: headers,
        extraData: body,
        connectTimeout: ApiConfig.CONNECT_TIMEOUT,
        readTimeout: ApiConfig.READ_TIMEOUT,
        expectDataType: http.HttpDataType.STRING,
        usingCache: false
      };

      const response: http.HttpResponse = await httpRequest.request(url, options);
      const result: HttpResult = {
        statusCode: response.responseCode as number,
        body: typeof response.result === 'string' ? response.result : JSON.stringify(response.result),
        header: HttpUtil.parseHeader(response.header)
      };
      Logger.info(MODULE, `${method} ${url} -> ${result.statusCode}`);
      return result;
    } catch (err) {
      const error: BusinessError = err as BusinessError;
      Logger.error(MODULE, `${method} ${url} failed: ${error.message}`);
      throw new Error(error.message);
    } finally {
      httpRequest.destroy();
    }
  }

  private static toHttpMethod(method: HttpMethod): http.RequestMethod {
    switch (method) {
      case HttpMethod.GET: return http.RequestMethod.GET;
      case HttpMethod.POST: return http.RequestMethod.POST;
      case HttpMethod.PUT: return http.RequestMethod.PUT;
      case HttpMethod.DELETE: return http.RequestMethod.DELETE;
      default: return http.RequestMethod.GET;
    }
  }

  private static parseHeader(header: Object): Record<string, string> {
    const result: Record<string, string> = {};
    if (header === null || header === undefined) {
      return result;
    }
    const entries: [string, string][] = Object.entries(header) as [string, string][];
    for (const entry of entries) {
      result[entry[0]] = entry[1];
    }
    return result;
  }
}