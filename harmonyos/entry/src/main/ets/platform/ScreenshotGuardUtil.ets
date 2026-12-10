
import { window } from '@kit.ArkUI';
import { common } from '@kit.AbilityKit';
import { Logger } from '../utils/Logger';

const MODULE: string = 'ScreenshotGuardUtil';

/**
 * 截图保护封装
 * 设置窗口 FLAG_SECURE 禁止截屏/录屏
 * MFR-06.4 内容管理截图保护, NFR-03.9 截图敏感内容保护
 *
 * S.PLAT.03 修复：接收 context 参数（而非 windowStage），
 * 内部通过 window.getLastWindow(context) 获取主窗口，
 * 避免 windowStage 传 null 导致截图保护未生效。
 */
export class ScreenshotGuardUtil {
  /**
   * 启用截图保护（禁止截屏/录屏）
   * S.PLAT.03 修复：接收 context，内部获取主窗口
   */
  static async enable(context: common.Context): Promise<void> {
    try {
      const mainWindow: window.Window = await window.getLastWindow(context);
      await mainWindow.setWindowPrivacyMode(true);
      Logger.info(MODULE, 'Screenshot guard enabled');
    } catch (err) {
      Logger.error(MODULE, `enable failed: ${JSON.stringify(err)}`);
    }
  }

  /**
   * 禁用截图保护
   * S.PLAT.03 修复：接收 context，内部获取主窗口
   */
  static async disable(context: common.Context): Promise<void> {
    try {
      const mainWindow: window.Window = await window.getLastWindow(context);
      await mainWindow.setWindowPrivacyMode(false);
      Logger.info(MODULE, 'Screenshot guard disabled');
    } catch (err) {
      Logger.error(MODULE, `disable failed: ${JSON.stringify(err)}`);
    }
  }
}