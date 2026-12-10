/**
 * 计算机知识查询软件 — Axios 封装测试
 * 覆盖请求拦截（token 注入）、响应拦截（错误处理）、类型安全请求封装
 * 使用 jest.hoisted 在模块加载前建立 axios mock
 */

import type { InternalAxiosRequestConfig } from 'axios'

const mockAxios = jest.hoisted(() => {
  const instance = {
    interceptors: {
      request: { use: jest.fn() },
      response: { use: jest.fn() },
    },
    get: jest.fn(),
    post: jest.fn(),
    put: jest.fn(),
    patch: jest.fn(),
  }
  return { create: jest.fn(() => instance), instance }
})

jest.mock('axios', () => ({
  default: { create: mockAxios.create },
}))

import {
  createApiClient,
  get,
  post,
  put,
  patch,
  setToken,
  clearToken,
  API_BASE_PREFIX,
} from './client'

// 模拟 window.location.assign（jsdom 默认不实现导航）
const assignMock = jest.fn()
const originalAssign = window.location.assign
beforeAll(() => {
  window.location.assign = assignMock
})
afterAll(() => {
  window.location.assign = originalAssign
})

describe('API 基础常量', () => {
  test('API_BASE_PREFIX 为 /api/v1', () => {
    expect(API_BASE_PREFIX).toBe('/api/v1')
  })
})

describe('token 持久化', () => {
  test('setToken 写入 localStorage', () => {
    setToken('token-abc')
    expect(localStorage.getItem('ckq_token')).toBe('token-abc')
  })

  test('clearToken 移除 localStorage 中的 token', () => {
    localStorage.setItem('ckq_token', 'token-abc')
    clearToken()
    expect(localStorage.getItem('ckq_token')).toBeNull()
  })
})

describe('类型安全请求封装', () => {
  test('get 调用 apiClient.get 并返回 response.data', async () => {
    const data = { total: 8, list: [] }
    mockAxios.instance.get.mockResolvedValue({ data })
    await expect(get('/domains')).resolves.toEqual(data)
    expect(mockAxios.instance.get).toHaveBeenCalledWith('/domains', { params: undefined })
  })

  test('get 透传 params', async () => {
    mockAxios.instance.get.mockResolvedValue({ data: {} })
    await get('/search', { q: '进程' })
    expect(mockAxios.instance.get).toHaveBeenCalledWith('/search', { params: { q: '进程' } })
  })

  test('post 调用 apiClient.post 并返回 response.data', async () => {
    const data = { token: 'abc' }
    const body = { 账号: 'user1', 密码: 'pw' }
    mockAxios.instance.post.mockResolvedValue({ data })
    await expect(post('/auth/login', body)).resolves.toEqual(data)
    expect(mockAxios.instance.post).toHaveBeenCalledWith('/auth/login', body)
  })

  test('put 调用 apiClient.put 并返回 response.data', async () => {
    mockAxios.instance.put.mockResolvedValue({ data: { recordId: 'R1' } })
    await expect(put('/reading-progress/B1', { lastChapterId: 'C1' })).resolves.toEqual({
      recordId: 'R1',
    })
    expect(mockAxios.instance.put).toHaveBeenCalledWith('/reading-progress/B1', { lastChapterId: 'C1' })
  })

  test('patch 调用 apiClient.patch 并返回 response.data', async () => {
    mockAxios.instance.patch.mockResolvedValue({ data: { success: true } })
    await expect(patch('/admin/kp/1', { status: '下架' })).resolves.toEqual({ success: true })
  })
})

describe('请求拦截器', () => {
  test('token 存在时注入 Authorization 头', () => {
    const onRequest = mockAxios.instance.interceptors.request.use.mock.calls[0][0]
    localStorage.setItem('ckq_token', 'token-abc')
    const config = { headers: {} } as InternalAxiosRequestConfig
    const result = onRequest(config)
    expect(result.headers.Authorization).toBe('Bearer token-abc')
  })

  test('无 token 时不注入 Authorization 头', () => {
    const onRequest = mockAxios.instance.interceptors.request.use.mock.calls[0][0]
    localStorage.removeItem('ckq_token')
    const config = { headers: {} } as InternalAxiosRequestConfig
    const result = onRequest(config)
    expect(result.headers.Authorization).toBeUndefined()
  })
})

describe('响应拦截器错误处理', () => {
  const getResponseErrorHandler = () =>
    mockAxios.instance.interceptors.response.use.mock.calls[0][1]

  test('401 清除 token 并跳转登录页', async () => {
    localStorage.setItem('ckq_token', 'token-abc')
    const error = { response: { status: 401, data: { message: '未认证' } } }
    await expect(getResponseErrorHandler()(error)).rejects.toThrow('未认证')
    expect(localStorage.getItem('ckq_token')).toBeNull()
    expect(assignMock).toHaveBeenCalledWith('/login')
  })

  test('403 拒绝访问并拒绝 Promise', async () => {
    const error = { response: { status: 403, data: { message: '权限不足' } } }
    await expect(getResponseErrorHandler()(error)).rejects.toThrow('权限不足')
  })

  test('404 资源不存在并拒绝 Promise', async () => {
    const error = { response: { status: 404, data: { message: '资源不存在' } } }
    await expect(getResponseErrorHandler()(error)).rejects.toThrow('资源不存在')
  })

  test('400 字段校验失败并拒绝 Promise', async () => {
    const error = { response: { status: 400, data: { message: '校验失败', details: ['字段'] } } }
    await expect(getResponseErrorHandler()(error)).rejects.toThrow('校验失败')
  })

  test('网络层错误返回网络提示', async () => {
    const error = { request: {}, message: 'network' }
    await expect(getResponseErrorHandler()(error)).rejects.toThrow('网络错误，请检查网络连接')
  })

  test('请求配置错误原样拒绝', async () => {
    const error = { message: 'config error' }
    await expect(getResponseErrorHandler()(error)).rejects.toEqual(error)
  })
})

describe('createApiClient', () => {
  test('注册请求与响应拦截器', () => {
    createApiClient()
    expect(mockAxios.instance.interceptors.request.use).toHaveBeenCalled()
    expect(mockAxios.instance.interceptors.response.use).toHaveBeenCalled()
  })
})