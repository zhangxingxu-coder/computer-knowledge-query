import { RouterUtil, RouteName } from '../router/RouterConfig';
import { StatusToggle } from '../components/StatusToggle';
import { ScreenshotGuard } from '../components/ScreenshotGuard';
import { AuditLogList } from '../components/AuditLogList';
import { EmptyState } from '../components/EmptyState';
import { ContentAdminViewModel } from '../viewmodels/ContentAdminViewModel';

/**
 * 内容管理首页
 * 内容列表 + 上下架操作 StatusToggle（MFR-06.5）
 * 截图保护 ScreenshotGuard（MFR-06.4）
 */
@Entry
@Component
export struct ContentAdminPage {
  @State vm: ContentAdminViewModel = new ContentAdminViewModel();

  aboutToAppear(): void {
    this.vm.loadAuditLogs();
  }

  build() {
    Column() {
      // 截图保护（S.PLAT.03 修复：传递 context 而非 null，内部通过 window.getLastWindow 获取主窗口）
      ScreenshotGuard({
        guardEnabled: this.vm.screenshotGuardEnabled,
        context: getContext(this)
      })

      // 顶部导航
      Row() {
        Text('←')
          .fontSize(22)
          .onClick(() => {
            RouterUtil.pop();
          })
        Text('内容管理')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
        Blank()
        Text('+ 知识点')
          .fontSize(14)
          .fontColor($r('app.color.primary_color'))
          .onClick(() => {
            RouterUtil.push(RouteName.KNOWLEDGE_POINT_EDIT);
          })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      // 操作入口
      Row() {
        this.ActionCard('知识点录入', () => {
          RouterUtil.push(RouteName.KNOWLEDGE_POINT_EDIT);
        })
        this.ActionCard('著作录入', () => {
          RouterUtil.push(RouteName.BOOK_EDIT);
        })
        this.ActionCard('审计日志', () => {
          RouterUtil.push(RouteName.AUDIT_LOG);
        })
      }
      .width('100%')
      .padding(12)
      .justifyContent(FlexAlign.SpaceAround)

      // 上下架开关
      Row() {
        Text('截图保护')
          .fontSize(14)
          .layoutWeight(1)
        StatusToggle({
          isOn: this.vm.screenshotGuardEnabled,
          onToggle: (isOn: boolean) => {
            this.vm.setScreenshotGuard(isOn);
          }
        })
      }
      .width('100%')
      .padding(16)

      if (this.vm.error !== null) {
        EmptyState({ message: this.vm.error })
      } else if (this.vm.isLoading) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else {
        // 审计日志列表
        AuditLogList({ logs: this.vm.auditLogs })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }

  @Builder
  ActionCard(title: string, action: () => void) {
    Column() {
      Text(title)
        .fontSize(14)
        .fontColor($r('app.color.primary_color'))
    }
    .width(100)
    .height(60)
    .justifyContent(FlexAlign.Center)
    .backgroundColor($r('app.color.card_background'))
    .borderRadius(8)
    .onClick(() => {
      action();
    })
  }
}