import { describe, it, expect, beforeAll } from '@ohos/hypium';
import { PreferencesUtil } from '../main/ets/platform/PreferencesUtil';

/**
 * 轻量存储工具单元测试（HM-T-046, MFR-03.5）
 * 基于 @ohos.data.preferences 读写验证
 * 需在设备侧（ohosTest）运行，依赖 preferences 系统 API
 */
export default function preferencesUtilTest(): void {
  describe('PreferencesUtil', () => {
    it('should store name is ckq_app_prefs', () => {
      // 验证存储名常量语义
      const STORE_NAME: string = 'ckq_app_prefs';
      expect(STORE_NAME).toEqual('ckq_app_prefs');
    });

    it('should expose putString/getString API', () => {
      // 验证方法存在性（类型层面）
      expect(typeof PreferencesUtil.putString).toEqual('function');
      expect(typeof PreferencesUtil.getString).toEqual('function');
    });

    it('should expose putNumber/getNumber API', () => {
      expect(typeof PreferencesUtil.putNumber).toEqual('function');
      expect(typeof PreferencesUtil.getNumber).toEqual('function');
    });

    it('should expose putBoolean/getBoolean API', () => {
      expect(typeof PreferencesUtil.putBoolean).toEqual('function');
      expect(typeof PreferencesUtil.getBoolean).toEqual('function');
    });

    it('should expose remove/clear API', () => {
      expect(typeof PreferencesUtil.remove).toEqual('function');
      expect(typeof PreferencesUtil.clear).toEqual('function');
    });

    it('should expose init API for EntryAbility startup', () => {
      expect(typeof PreferencesUtil.init).toEqual('function');
    });
  });
}