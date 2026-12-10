import { common, ConfigurationConstant } from '@kit.AbilityKit';
import { PreferencesUtil } from './PreferencesUtil';
import { Logger } from '../utils/Logger';

const MODULE: string = 'ThemeUtil';
const KEY_THEME_MODE: string = 'theme_mode';

/**
 * 主题模式
 */
export enum ThemeMode {
  /** 跟随系统 */
  SYSTEM = 'system',
  /** 浅色 */
  LIGHT = 'light',
  /** 深色 */
  DARK = 'dark'
}

/**
 * 主题封装
 * 基于 ArkUI ColorMode 浅色/深色切换
 * 跟随系统或手动切换（NFR-04.5/NFR-06.2 深色模式）
 */
export class ThemeUtil {
  private static context: common.UIAbilityContext | null = null;
  private static currentMode: ThemeMode = ThemeMode.SYSTEM;

  /**
   * 初始化
   */
  static init(context: common.UIAbilityContext): void {
    ThemeUtil.context = context;
    // 从 preferences 读取主题偏好
    PreferencesUtil.getString(KEY_THEME_MODE, ThemeMode.SYSTEM).then((mode: string): void => {
      ThemeUtil.currentMode = ThemeUtil.parseMode(mode);
      ThemeUtil.applyMode();
    });
  }

  private static parseMode(mode: string): ThemeMode {
    if (mode === ThemeMode.LIGHT) {
      return ThemeMode.LIGHT;
    } else if (mode === ThemeMode.DARK) {
      return ThemeMode.DARK;
    }
    return ThemeMode.SYSTEM;
  }

  /**
   * 切换主题模式
   */
  static async setMode(mode: ThemeMode): Promise<void> {
    ThemeUtil.currentMode = mode;
    await PreferencesUtil.putString(KEY_THEME_MODE, mode);
    ThemeUtil.applyMode();
    Logger.info(MODULE, `Theme mode set to ${mode}`);
  }

  /**
   * 获取当前主题模式
   */
  static getMode(): ThemeMode {
    return ThemeUtil.currentMode;
  }

  /**
   * 判断当前是否为深色模式
   */
  static isDarkMode(): boolean {
    if (ThemeUtil.currentMode === ThemeMode.DARK) {
      return true;
    }
    if (ThemeUtil.currentMode === ThemeMode.SYSTEM) {
      // 跟随系统，默认返回浅色（实际场景读取系统配置）
      return false;
    }
    return false;
  }

  private static applyMode(): void {
    if (ThemeUtil.context === null) {
      return;
    }
    const appContext = ThemeUtil.context.getApplicationContext();
    if (ThemeUtil.currentMode === ThemeMode.DARK) {
      appContext.setColorMode(ConfigurationConstant.ColorMode.COLOR_MODE_DARK);
    } else if (ThemeUtil.currentMode === ThemeMode.LIGHT) {
      appContext.setColorMode(ConfigurationConstant.ColorMode.COLOR_MODE_LIGHT);
    } else {
      appContext.setColorMode(ConfigurationConstant.ColorMode.COLOR_MODE_NOT_SET);
    }
  }
}