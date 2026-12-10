import { preferences } from '@kit.ArkData';
import { common } from '@kit.AbilityKit';
import { Logger } from '../utils/Logger';

const MODULE: string = 'PreferencesUtil';
const STORE_NAME: string = 'ckq_app_prefs';

/**
 * 轻量存储封装
 * 基于 @ohos.data.preferences
 * 用于阅读偏好（字号档位、阅读方向）、搜索历史、主题状态等轻量数据
 * MFR-03.5 阅读偏好持久化
 */
export class PreferencesUtil {
  private static store: preferences.Preferences | null = null;

  /**
   * 初始化（必须在 EntryAbility 启动时调用）
   */
  static init(context: common.UIAbilityContext): void {
    PreferencesUtil.store = preferences.getPreferencesSync(context, { name: STORE_NAME });
    Logger.info(MODULE, 'Preferences initialized');
  }

  private static getStore(): preferences.Preferences {
    if (PreferencesUtil.store === null) {
      throw new Error('PreferencesUtil 未初始化，请先调用 init()');
    }
    return PreferencesUtil.store;
  }

  static async putString(key: string, value: string): Promise<void> {
    const store: preferences.Preferences = PreferencesUtil.getStore();
    store.putSync(key, value);
    await store.flush();
  }

  static async getString(key: string, defaultValue: string): Promise<string> {
    const store: preferences.Preferences = PreferencesUtil.getStore();
    const value: preferences.ValueType = store.getSync(key, defaultValue);
    return typeof value === 'string' ? value : defaultValue;
  }

  static async putNumber(key: string, value: number): Promise<void> {
    const store: preferences.Preferences = PreferencesUtil.getStore();
    store.putSync(key, value);
    await store.flush();
  }

  static async getNumber(key: string, defaultValue: number): Promise<number> {
    const store: preferences.Preferences = PreferencesUtil.getStore();
    const value: preferences.ValueType = store.getSync(key, defaultValue);
    return typeof value === 'number' ? value : defaultValue;
  }

  static async putBoolean(key: string, value: boolean): Promise<void> {
    const store: preferences.Preferences = PreferencesUtil.getStore();
    store.putSync(key, value);
    await store.flush();
  }

  static async getBoolean(key: string, defaultValue: boolean): Promise<boolean> {
    const store: preferences.Preferences = PreferencesUtil.getStore();
    const value: preferences.ValueType = store.getSync(key, defaultValue);
    return typeof value === 'boolean' ? value : defaultValue;
  }

  static async remove(key: string): Promise<void> {
    const store: preferences.Preferences = PreferencesUtil.getStore();
    store.deleteSync(key);
    await store.flush();
  }

  static async clear(): Promise<void> {
    const store: preferences.Preferences = PreferencesUtil.getStore();
    store.clearSync();
    await store.flush();
  }
}