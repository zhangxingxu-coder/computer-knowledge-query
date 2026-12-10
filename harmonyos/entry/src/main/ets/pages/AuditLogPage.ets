import { RouterUtil, RouteName } from '../router/RouterConfig';
import { AuditLogList } from '../components/AuditLogList';
import { EmptyState } from '../components/EmptyState';
import { ContentAdminViewModel } from '../viewmodels/ContentAdminViewModel';

/**
 * 审计日志页
 * AuditLogList 操作审计记录（NFR-03.4）
 * 调用 API-26 GET /api/v1/admin/audit-logs
 */
@Entry
@Component
export struct AuditLogPage {
  @State vm: ContentAdminViewModel = new ContentAdminViewModel();

  aboutToAppear(): void {
    this.vm.loadAuditLogs();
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
        Text('审计日志')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      if (this.vm.error !== null) {
        EmptyState({ message: this.vm.error })
      } else if (this.vm.isLoading && this.vm.auditLogs.length === 0) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else if (this.vm.auditLogs.length === 0) {
        EmptyState({ message: '暂无审计日志' })
      } else {
        AuditLogList({ logs: this.vm.auditLogs })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}