import { RouterUtil, RouteName } from '../router/RouterConfig';
import { LoginForm } from '../components/LoginForm';
import { BiometricAuthenticator } from '../components/BiometricAuthenticator';
import { AuthViewModel } from '../viewmodels/AuthViewModel';
import { BiometricAuthUtil, BiometricAuthCallback } from '../platform/BiometricAuthUtil';

/**
 * 登录页
 * LoginForm 账号密码 + BiometricAuthenticator 生物识别登录（MFR-05.1）
 * 调用 API-17 POST /api/v1/auth/login
 * 错误提示不泄露账号/密码（FR-05.4）
 * 锁定提示（MFR-05.4）
 * 未登录内容访问引导登录后返回原内容（MFR-05.5）
 */
@Entry
@Component
export struct LoginPage {
  @State vm: AuthViewModel = new AuthViewModel();
  @State username: string = '';
  @State password: string = '';
  @State redirect: string = '';

  aboutToAppear(): void {
    const params: Record<string, string>[] | undefined = RouterUtil.getStack()?.getParamByName(RouteName.LOGIN) as Record<string, string>[] | undefined;
    if (params !== undefined && params.length > 0) {
      const param = params[0] as Record<string, string>;
      if (param.redirect !== undefined) {
        this.redirect = param.redirect as string;
      }
    }
    this.vm.initSession();
  }

  build() {
    Column() {
      // 顶部导航
      Row() {
        Text('←')
          .fontSize(22)
          .onClick(() => {
            RouterUtil.pop();
          })
        Text('登录')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      Column() {
        LoginForm({
          username: this.username,
          password: this.password,
          error: this.vm.error !== null ? this.vm.error : '',
          lockMessage: this.vm.lockMessage !== null ? this.vm.lockMessage : '',
          biometricEnabled: this.vm.biometricEnabled,
          onUsernameChange: (v: string) => {
            this.username = v;
          },
          onPasswordChange: (v: string) => {
            this.password = v;
          },
          onLogin: () => {
            this.vm.login(this.username, this.password).then(() => {
              if (this.vm.isLoggedIn) {
                this.onLoginSuccess();
              }
            });
          },
          onBiometricLogin: () => {
            this.startBiometricLogin();
          }
        })

        if (this.vm.biometricEnabled) {
          BiometricAuthenticator({
            isAvailable: true,
            onAuthSuccess: () => {
              this.startBiometricLogin();
            },
            onAuthFail: (message: string) => {
              this.vm.error = message;
            },
            onUnsupported: (message: string) => {
              this.vm.error = message;
            }
          })
        }
      }
      .width('100%')
      .padding({ top: 40 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }

  /**
   * 生物识别登录（MFR-05.1）
   *
   * S.AUTH.03 修复：生物识别登录前检查 username/password 非空，
   * 若为空则提示用户先输入账号密码，禁止空密码明文传递。
   */
  private startBiometricLogin(): void {
    const callback: BiometricAuthCallback = {
      onSuccess: () => {
        // S.AUTH.03 修复：生物识别登录前检查账号密码非空
        if (this.username.length === 0 || this.password.length === 0) {
          this.vm.error = '请先输入账号和密码后再使用生物识别登录';
          return;
        }
        // 生物识别通过后自动调用 API-17 登录
        this.vm.biometricLogin(this.username, this.password).then(() => {
          if (this.vm.isLoggedIn) {
            this.onLoginSuccess();
          }
        });
      },
      onFail: (message: string) => {
        this.vm.error = message;
      },
      onUnsupported: (message: string) => {
        this.vm.error = message;
      }
    };
    BiometricAuthUtil.authenticate(callback);
  }

  /**
   * 登录成功处理（MFR-05.5）
   */
  private onLoginSuccess(): void {
    if (this.redirect.length > 0) {
      // 返回原访问内容页
      RouterUtil.popToName(this.redirect);
    } else {
      RouterUtil.pop();
    }
  }
}