/**
 * 计算机知识查询软件 — Axios HTTP 客户端封装
 *
 * 严格遵循 design.md 第 2/6 章：
 * - 所有请求路径以 /api/v1/ 前缀
 * - 拦截器统一 token 注入与错误码处理
 * - TypeScript 泛型类型安全响应，禁止 any
 */

import axios, {
  type AxiosError,
  type AxiosInstance,
  type AxiosResponse,
  type InternalAxiosRequestConfig,
} from 'axios'
import type { ErrorResponse } from '@/types'

/** API 统一前缀（design.md 6.1 / NFR-04.3 接口版本化） */
export const API_BASE_PREFIX = '/api/v1'

/** 默认超时（毫秒）— 满足 NFR-01.1 搜索 ≤2 秒 */
const DEFAULT_TIMEOUT = 10000

/** 请求拦截器配置：注入 Authorization token */
function onRequest(config: InternalAxiosRequestConfig): InternalAxiosRequestConfig {
  // 从 localStorage 读取 token（会话状态持久化，FR-05.1）
  const token = localStorage.getItem('ckq_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
}

/** 响应拦截器错误处理：统一错误码处理 */
function onResponseError(error: AxiosError<ErrorResponse>): Promise<never> {
  if (error.response) {
    const { status, data } = error.response
    const message = data?.message ?? '请求失败'
    switch (status) {
      case 401: {
        // 未认证：清除会话并跳转登录页（FR-05.3 阅读正文跳转登录页）
        localStorage.removeItem('ckq_token')
        window.location.assign('/login')
        break
      }
      case 403: {
        // 无权限（NFR-03.3 权限隔离）
        console.error('[Auth] 权限不足：', message)
        break
      }
      case 404: {
        // 资源不存在（FR-01.6/FR-02.6/FR-03.7/FR-03.8）
        console.error('[NotFound] 资源不存在：', message)
        break
      }
      case 400: {
        // 字段校验失败（FR-06.4 缺失字段明细）
        console.error('[Validation] 字段校验失败：', message, data?.details ?? '')
        break
      }
      default: {
        console.error(`[Http ${status}]`, message)
      }
    }
    return Promise.reject(new Error(message))
  }
  if (error.request) {
    // 网络层错误（未收到响应）
    console.error('[Network] 网络错误，未收到响应')
    return Promise.reject(new Error('网络错误，请检查网络连接'))
  }
  // 请求配置错误
  console.error('[Request] 请求配置错误：', error.message)
  return Promise.reject(error)
}

/**
 * 创建 Axios 实例
 */
export function createApiClient(): AxiosInstance {
  const client = axios.create({
    baseURL: API_BASE_PREFIX,
    timeout: DEFAULT_TIMEOUT,
    headers: {
      'Content-Type': 'application/json',
      Accept: 'application/json',
    },
  })

  // 请求拦截器：统一 token 注入
  client.interceptors.request.use(onRequest, (error) => Promise.reject(error))

  // 响应拦截器：统一错误处理
  client.interceptors.response.use(
    (response: AxiosResponse) => response,
    onResponseError,
  )

  return client
}

/** 全局单例 Axios 实例 */
export const apiClient: AxiosInstance = createApiClient()

/**
 * 类型安全的 GET 请求封装
 * 使用泛型 T 约束响应数据类型，禁止 any
 */
export async function get<T>(
  url: string,
  params?: Record<string, unknown>,
): Promise<T> {
  const response = await apiClient.get<T>(url, { params })
  return response.data
}

/**
 * 类型安全的 POST 请求封装
 */
export async function post<T>(
  url: string,
  data?: Record<string, unknown>,
): Promise<T> {
  const response = await apiClient.post<T>(url, data)
  return response.data
}

/**
 * 类型安全的 PUT 请求封装
 */
export async function put<T>(
  url: string,
  data?: Record<string, unknown>,
): Promise<T> {
  const response = await apiClient.put<T>(url, data)
  return response.data
}

/**
 * 类型安全的 PATCH 请求封装
 */
export async function patch<T>(
  url: string,
  data?: Record<string, unknown>,
): Promise<T> {
  const response = await apiClient.patch<T>(url, data)
  return response.data
}

/**
 * token setter（登录成功后由 authApi 调用）
 */
export function setToken(token: string): void {
  localStorage.setItem('ckq_token', token)
}

/**
 * token 清除（退出登录时调用）
 */
export function clearToken(): void {
  localStorage.removeItem('ckq_token')
}