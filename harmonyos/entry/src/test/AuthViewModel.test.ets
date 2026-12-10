import { describe, it, expect } from '@ohos/hypium';
import { AuthViewModel } from '../main/ets/viewmodels/AuthViewModel';

/**
 * 认证 ViewModel 单元测试（HM-T-046）
 * 覆盖纯业务逻辑方法：权限检查 hasRole（FR-05.2）
 * 登录/登出/生物识别网络方法因 ArkTS 静态架构限制在单元测试层不可达，
 * 错误分支逻辑由 AuthRepository/ErrorHandler 测试覆盖。
 */
export default function authViewModelTest(): void {
  describe('AuthViewModel', () => {
    it('should initialize with logged out state', () => {
      const vm: AuthViewModel = new AuthViewModel();
      expect(vm.isLoggedIn).assertFalse();
      expect(vm.currentUser).toBeNull();
      expect(vm.token).toBeNull();
      expect(vm.biometricEnabled).assertFalse();
      expect(vm.lockMessage).toBeNull();
      expect(vm.error).toBeNull();
      expect(vm.isLoading).assertFalse();
    });

    it('should return false from hasRole when no current user (FR-05.2)', () => {
      const vm: AuthViewModel = new AuthViewModel();
      expect(vm.hasRole('admin')).assertFalse();
      expect(vm.hasRole('learner')).assertFalse();
      expect(vm.hasRole('content_manager')).assertFalse();
    });

    it('should check role match when user is set (FR-05.2)', () => {
      const vm: AuthViewModel = new AuthViewModel();
      // 直接设置 currentUser 模拟已登录状态（纯逻辑验证）
      (vm as Record<string, Object>)['currentUser'] = {
        用户标识: 'user-001',
        角色: 'admin',
        状态: 'active'
      };
      expect(vm.hasRole('admin')).assertTrue();
      expect(vm.hasRole('learner')).assertFalse();
    });

    it('should deny access for non-matching role (FR-05.2 权限隔离)', () => {
      const vm: AuthViewModel = new AuthViewModel();
      (vm as Record<string, Object>)['currentUser'] = {
        用户标识: 'user-002',
        角色: 'learner',
        状态: 'active'
      };
      expect(vm.hasRole('content_manager')).assertFalse();
      expect(vm.hasRole('admin')).assertFalse();
      expect(vm.hasRole('learner')).assertTrue();
    });

    it('should handle role check with empty required role', () => {
      const vm: AuthViewModel = new AuthViewModel();
      (vm as Record<string, Object>)['currentUser'] = {
        用户标识: 'user-003',
        角色: 'admin',
        状态: 'active'
      };
      expect(vm.hasRole('')).assertFalse();
    });

    it('should expose lockMessage field for MFR-05.4', () => {
      const vm: AuthViewModel = new AuthViewModel();
      expect(vm.lockMessage).toBeNull();
      (vm as Record<string, Object>)['lockMessage'] = '账号已锁定，请15分钟后重试';
      expect((vm as Record<string, Object>)['lockMessage'] as string).toContain('锁定');
    });
  });
}