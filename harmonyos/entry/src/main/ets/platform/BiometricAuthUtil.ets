import { userAuth } from '@kit.UserAuthenticationKit';
import { cryptoFramework } from '@kit.CryptoArchitectureKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { Logger } from '../utils/Logger';

const MODULE: string = 'BiometricAuthUtil';

/**
 * 生物识别认证结果回调
 */
export interface BiometricAuthCallback {
  onSuccess: () => void;
  onFail: (message: string) => void;
  onUnsupported: (message: string) => void;
}

/**
 * 生物识别封装
 * 基于 @ohos.userIAM.userAuth
 * 支持指纹/面容识别，校验结果回调
 * 不支持时降级为账号密码登录（MFR-05.1 降级策略，R-M06）
 * NFR-03.4 生物识别
 */
export class BiometricAuthUtil {
  /**
   * 检测生物识别可用性
   */
  static isAvailable(): boolean {
    try {
      // 检查是否支持生物识别（getAvailableStatus 返回 void，不支持时抛异常）
      userAuth.getAvailableStatus(
        userAuth.UserAuthType.FINGERPRINT,
        userAuth.AuthTrustLevel.ATL1
      );
      return true;
    } catch (e) {
      // 不支持指纹，尝试面容
    }
    try {
      userAuth.getAvailableStatus(
        userAuth.UserAuthType.FACE,
        userAuth.AuthTrustLevel.ATL1
      );
      return true;
    } catch (e) {
      return false;
    }
  }

  /**
   * 启动生物识别认证
   * @param callback 认证结果回调
   *
   * S.AUTH.01 修复：challenge 使用 cryptoFramework.createRandom() 生成 16 字节加密安全随机数，
   * 每次 authenticate 调用生成新 challenge，禁止硬编码固定值（CWE-294 防重放攻击）。
   */
  static async authenticate(callback: BiometricAuthCallback): Promise<void> {
    if (!BiometricAuthUtil.isAvailable()) {
      Logger.warn(MODULE, 'Biometric auth not supported, fallback to password');
      callback.onUnsupported('设备不支持生物识别，请使用账号密码登录');
      return;
    }

    try {
      // 生成加密安全随机 challenge（16 字节），每次认证唯一（S.AUTH.01 修复）
      const random: cryptoFramework.Random = cryptoFramework.createRandom();
      const randomBlob: cryptoFramework.DataBlob = await random.generateRandom(16);
      const challenge: Uint8Array = randomBlob.data;

      const authParam: userAuth.AuthParam = {
        challenge: challenge,
        authType: [userAuth.UserAuthType.FINGERPRINT, userAuth.UserAuthType.FACE],
        authTrustLevel: userAuth.AuthTrustLevel.ATL1
      };

      const widgetParam: userAuth.WidgetParam = {
        title: '生物识别登录'
      };

      const auth: userAuth.UserAuthInstance = userAuth.getUserAuthInstance(authParam, widgetParam);

      auth.on('result', {
        onResult: (result: userAuth.UserAuthResult): void => {
          if (result.result === userAuth.UserAuthResultCode.SUCCESS) {
            Logger.info(MODULE, 'Biometric auth success');
            callback.onSuccess();
          } else {
            Logger.warn(MODULE, `Biometric auth failed, code=${result.result}`);
            callback.onFail('生物识别验证失败，请重试');
          }
        }
      });

      auth.start();
      Logger.info(MODULE, 'Biometric auth started');
    } catch (err) {
      const error: BusinessError = err as BusinessError;
      Logger.error(MODULE, `Biometric auth error: ${error.message}`);
      callback.onFail('生物识别启动失败，请使用账号密码登录');
    }
  }
}