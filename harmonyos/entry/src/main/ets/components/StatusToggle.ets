/**
 * 上下架开关组件
 * 上架/下架状态切换（MFR-06.5）
 */
@ComponentV2
export struct StatusToggle {
  @Param isOn: boolean = false;
  @Event onToggle: (isOn: boolean) => void = () => {};

  build() {
    Toggle({ type: ToggleType.Switch, isOn: this.isOn })
      .width(44)
      .height(24)
      .onChange((isOn: boolean) => {
        this.onToggle(isOn);
      })
  }
}