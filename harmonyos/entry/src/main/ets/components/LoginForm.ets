/**
 * 登录表单组件
 * 账号密码输入 + 生物识别登录按钮（FR-05.1/MFR-05.1）
 */
@ComponentV2
export struct LoginForm {
  @Param username: string = '';
  @Param password: string = '';
  @Param error: string = '';
  @Param lockMessage: string = '';
  @Param biometricEnabled: boolean = false;
  @Event onUsernameChange: (v: string) => void = () => {};
  @Event onPasswordChange: (v: string) => void = () => {};
  @Event onLogin: () => void = () => {};
  @Event onBiometricLogin: () => void = () => {};

  build() {
    Column() {
      Text('登录')
        .fontSize(24)
        .fontWeight(FontWeight.Bold)
        .margin({ bottom: 24 })

      TextInput({ text: this.username, placeholder: '账号' })
        .height(44)
        .onChange((v: string) => {
          this.onUsernameChange(v);
        })

      TextInput({ text: this.password, placeholder: '密码' })
        .type(InputType.Password)
        .height(44)
        .margin({ top: 12 })
        .onChange((v: string) => {
          this.onPasswordChange(v);
        })

      if (this.error.length > 0) {
        Text(this.error)
          .fontSize(12)
          .fontColor($r('app.color.error_color'))
          .margin({ top: 8 })
      }

      if (this.lockMessage.length > 0) {
        Text(this.lockMessage)
          .fontSize(12)
          .fontColor($r('app.color.error_color'))
          .margin({ top: 8 })
      }

      Button('登录')
        .width('100%')
        .height(44)
        .margin({ top: 16 })
        .onClick(() => {
          this.onLogin();
        })

      if (this.biometricEnabled) {
        Button('生物识别登录')
          .width('100%')
          .height(44)
          .margin({ top: 8 })
          .type(ButtonType.Capsule)
          .onClick(() => {
            this.onBiometricLogin();
          })
      }
    }
    .width('100%')
    .padding(24)
  }
}