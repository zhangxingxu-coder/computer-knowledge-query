/**
 * 计算机知识查询软件 — 认证 API
 *
 * 严格遵循 design.md 第 6.2.5 节接口清单（FR-05）
 */

import { post, get } from './client'
import { setToken, clearToken } from './client'
import type { LoginRequest, LoginResponse, SessionDTO, LogoutResponse } from '@/types'

/**
 * POST /api/v1/auth/login — 用户登录
 * 校验账号密码，签发会话（FR-05.1）；错误返回 401"账号或密码错误"（FR-05.4）
 */
export async function login(account: string, password: string): Promise<LoginResponse> {
  const req: LoginRequest = { 账号: account, 密码: password }
  const resp = await post<LoginResponse>('/auth/login', req)
  // 登录成功持久化 token（FR-05.1）
  setToken(resp.token)
  return resp
}

/**
 * POST /api/v1/auth/logout — 用户退出
 * 销毁会话（需登录）
 */
export async function logout(): Promise<LogoutResponse> {
  const resp = await post<LogoutResponse>('/auth/logout', {})
  clearToken()
  return resp
}

/**
 * GET /api/v1/auth/session — 会话状态
 * 返回当前登录用户与角色
 */
export function fetchSession(): Promise<SessionDTO> {
  return get<SessionDTO>('/auth/session')
}