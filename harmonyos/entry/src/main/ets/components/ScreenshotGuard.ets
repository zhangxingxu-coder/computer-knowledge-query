import { ScreenshotGuardUtil } from '../platform/ScreenshotGuardUtil';
import { common } from '@kit.AbilityKit';

/**
 * 截图保护组件
 * 禁止截屏/录屏（MFR-06.4）
 *
 * S.PLAT.03 修复：接收 context 参数（而非 windowStage），
 * 内部通过 window.getLastWindow(context) 获取主窗口，
 * 避免 windowStage 传 null 导致截图保护未生效。
 */
@ComponentV2
export struct ScreenshotGuard {
  @Param guardEnabled: boolean = false;
  @Param context: common.Context | null = null;

  build() {
    // 该组件不渲染 UI，仅控制窗口隐私模式
    // 在 onAppear 时启用/禁用截图保护
    Column() {}
      .width('100%')
      .height('100%')
      .onAppear(() => {
        // S.PLAT.03 修复：context 非 null 时启用/禁用截图保护
        if (this.context !== null) {
          if (this.guardEnabled) {
            ScreenshotGuardUtil.enable(this.context);
          } else {
            ScreenshotGuardUtil.disable(this.context);
          }
        }
      })
  }
}