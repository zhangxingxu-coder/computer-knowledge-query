import { HttpClientService } from '../services/HttpClientService';
import { ApiPath } from '../utils/ApiConfig';
import { UserDTO } from '../models/UserDTO';
import { CreateUserRequest } from '../models/UserDTO';
import { SuccessResponse, IdResponse, StatusUpdateRequest } from '../models/SessionDTO';
import { Logger } from '../utils/Logger';

const MODULE: string = 'UserManagerRepository';

/**
 * 用户管理 Repository
 * 封装 API-27~API-29 调用
 */
export class UserManagerRepository {
  /**
   * API-27: 用户列表
   * GET /api/v1/admin/users
   */
  static async getUsers(): Promise<UserDTO[]> {
    return await HttpClientService.get<UserDTO[]>(ApiPath.ADMIN_USERS, '', true);
  }

  /**
   * API-28: 创建用户
   * POST /api/v1/admin/users
   */
  static async createUser(username: string, password: string, role: string): Promise<IdResponse> {
    const request: CreateUserRequest = { username: username, password: password, role: role };
    return await HttpClientService.post<IdResponse>(ApiPath.ADMIN_USERS, request, true);
  }

  /**
   * API-29: 用户启用/禁用
   * PATCH /api/v1/admin/users/{userId}/status { 状态 }
   */
  static async toggleUserStatus(userId: string, status: string): Promise<SuccessResponse> {
    const body: StatusUpdateRequest = { status: status };
    return await HttpClientService.patch<SuccessResponse>(ApiPath.adminUserStatus(userId), body, true);
  }
}