import { pushService } from '@kit.PushKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { Logger } from '../utils/Logger';

const MODULE: string = 'PushUtil';

/**
 * 推送封装
 * 基于 @ohos.push
 * 获取 Push Token、注册推送回调、通知展示与点击跳转
 * MUC-03 接收推送通知
 */
export class PushUtil {
  /**
   * 获取 Push Token
   */
  static async getToken(): Promise<string> {
    try {
      const token: string = await pushService.getToken();
      Logger.info(MODULE, `Push token obtained: ${token.substring(0, 8)}...`);
      return token;
    } catch (err) {
      const error: BusinessError = err as BusinessError;
      Logger.error(MODULE, `getToken failed: ${error.message}`);
      return '';
    }
  }

  /**
   * 注册推送回调（点击通知跳转）
   */
  static registerCallback(): void {
    try {
      pushService.on('notificationClick', (data: pushService.NotificationEventData): void => {
        Logger.info(MODULE, `Notification clicked: ${JSON.stringify(data)}`);
        // TODO: 根据通知内容跳转对应内容页
      });
      Logger.info(MODULE, 'Push callback registered');
    } catch (err) {
      const error: BusinessError = err as BusinessError;
      Logger.error(MODULE, `registerCallback failed: ${error.message}`);
    }
  }

  /**
   * 注销推送回调
   */
  static unregisterCallback(): void {
    try {
      pushService.off('notificationClick');
      Logger.info(MODULE, 'Push callback unregistered');
    } catch (err) {
      const error: BusinessError = err as BusinessError;
      Logger.error(MODULE, `unregisterCallback failed: ${error.message}`);
    }
  }
}