import { UserDTO } from '../models/UserDTO';
import { UserManagerRepository } from '../repositories/UserManagerRepository';
import { AppError } from '../services/ErrorHandler';
import { Logger } from '../utils/Logger';

const MODULE: string = 'UserManagerViewModel';

/**
 * 用户管理 ViewModel
 * @Observed + 状态管理
 */
@Observed
export class UserManagerViewModel {
  users: UserDTO[] = [];
  isLoading: boolean = false;
  error: string | null = null;

  /**
   * 加载用户列表
   */
  async loadUsers(): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.users = await UserManagerRepository.getUsers();
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `loadUsers failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 创建用户
   */
  async createUser(username: string, password: string, role: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      await UserManagerRepository.createUser(username, password, role);
      await this.loadUsers();
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `createUser failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 切换用户状态（启用/禁用）
   */
  async toggleUserStatus(userId: string): Promise<void> {
    this.error = null;
    try {
      // 查找当前用户状态
      const user: UserDTO | undefined = this.users.find((u: UserDTO) => u.用户标识 === userId);
      const newStatus: string = user !== undefined && user.状态 === '启用' ? '禁用' : '启用';
      await UserManagerRepository.toggleUserStatus(userId, newStatus);
      await this.loadUsers();
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `toggleUserStatus failed: ${appError.message}`);
    }
  }
}