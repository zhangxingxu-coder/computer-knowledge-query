import { AbilityConstant, ConfigurationConstant, UIAbility, Want } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { window } from '@kit.ArkUI';
import { PreferencesUtil } from '../platform/PreferencesUtil';
import { RelationalStoreUtil } from '../platform/RelationalStoreUtil';
import { ThemeUtil } from '../platform/ThemeUtil';
import { MetricsUtil } from '../utils/MetricsUtil';
import { RouterUtil } from '../router/RouterConfig';

const DOMAIN: number = 0x0001;
const TAG: string = 'EntryAbility';

/**
 * 应用入口能力
 * 管理应用生命周期，初始化主题模式，配置窗口与路由栈
 */
export default class EntryAbility extends UIAbility {
  onCreate(want: Want, launchParam: AbilityConstant.LaunchParam): void {
    hilog.info(DOMAIN, TAG, 'onCreate');
    MetricsUtil.coldStartBegin();
    // 设置深色模式跟随系统
    this.context.getApplicationContext().setColorMode(ConfigurationConstant.ColorMode.COLOR_MODE_NOT_SET);
  }

  onDestroy(): void {
    hilog.info(DOMAIN, TAG, 'onDestroy');
  }

  onWindowStageCreate(windowStage: window.WindowStage): void {
    hilog.info(DOMAIN, TAG, 'onWindowStageCreate');
    // 初始化平台层
    PreferencesUtil.init(this.context);
    RelationalStoreUtil.init(this.context).then(() => {
      hilog.info(DOMAIN, TAG, 'RelationalStore initialized');
    });
    ThemeUtil.init(this.context);

    // B-01 修复：创建 NavPathStack 并设置到 RouterUtil
    const navPathStack: NavPathStack = new NavPathStack();
    RouterUtil.setStack(navPathStack);

    windowStage.loadContent('pages/MainPage', (err) => {
      if (err.code) {
        hilog.error(DOMAIN, TAG, 'loadContent failed: %{public}s', JSON.stringify(err));
        return;
      }
      hilog.info(DOMAIN, TAG, 'loadContent succeeded');
      MetricsUtil.coldStartEnd();
    });
  }

  onWindowStageDestroy(): void {
    hilog.info(DOMAIN, TAG, 'onWindowStageDestroy');
  }

  onForeground(): void {
    hilog.info(DOMAIN, TAG, 'onForeground');
  }

  onBackground(): void {
    hilog.info(DOMAIN, TAG, 'onBackground');
  }
}