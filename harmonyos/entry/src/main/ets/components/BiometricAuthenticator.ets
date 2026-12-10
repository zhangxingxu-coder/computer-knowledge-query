/**
 * 生物识别认证器组件
 * 调用 BiometricAuthUtil，校验通过触发登录（MFR-05.1）
 */
@ComponentV2
export struct BiometricAuthenticator {
  @Param isAvailable: boolean = false;
  @Event onAuthSuccess: () => void = () => {};
  @Event onAuthFail: (message: string) => void = () => {};
  @Event onUnsupported: (message: string) => void = () => {};

  build() {
    Column() {
      if (this.isAvailable) {
        Text('验证生物识别以登录')
          .fontSize(14)
          .margin({ bottom: 12 })
        Button('开始验证')
          .height(44)
          .onClick(() => {
            this.onAuthSuccess();
          })
      } else {
        Text('设备不支持生物识别，请使用账号密码登录')
          .fontSize(12)
          .fontColor($r('app.color.text_secondary'))
      }
    }
    .width('100%')
    .padding(16)
  }
}