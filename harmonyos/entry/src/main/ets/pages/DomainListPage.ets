import { RouterUtil, RouteName } from '../router/RouterConfig';
import { RefreshContainer } from '../components/RefreshContainer';
import { EmptyState } from '../components/EmptyState';
import { DomainViewModel } from '../viewmodels/DomainViewModel';
import { DomainDTO } from '../models/DomainDTO';

/**
 * 领域列表页
 * 领域列表，RefreshContainer 包裹支持下拉刷新（MFR-01.1）
 * 调用 API-01 GET /api/v1/domains，展示 ≥8 个领域（FR-01.1）
 */
@Entry
@Component
export struct DomainListPage {
  @State vm: DomainViewModel = new DomainViewModel();
  @State isRefreshing: boolean = false;

  aboutToAppear(): void {
    this.vm.loadDomains();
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
        Text('领域知识')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      if (this.vm.error !== null) {
        EmptyState({ message: this.vm.error })
      } else {
        RefreshContainer({
          isRefreshing: $isRefreshing,
          onRefresh: () => {
            this.vm.loadDomains(true).then(() => {
              this.isRefreshing = false;
            });
          },
          content: () => {
            this.DomainListContent()
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }

  @Builder
  DomainListContent() {
    if (this.vm.isLoading && this.vm.domainList.length === 0) {
      Column() {
        LoadingProgress()
          .width(40)
          .height(40)
        Text('加载中...')
          .fontSize(14)
          .margin({ top: 8 })
      }
      .width('100%')
      .height('100%')
      .justifyContent(FlexAlign.Center)
    } else if (this.vm.domainList.length === 0) {
      EmptyState({ message: '暂无领域数据' })
    } else {
      List({ space: 8 }) {
        ForEach(this.vm.domainList, (domain: DomainDTO) => {
          ListItem() {
            Column() {
              Text(domain.领域名称)
                .fontSize(16)
                .fontWeight(FontWeight.Medium)
                .fontColor($r('app.color.text_primary'))
              Text(domain.领域描述)
                .fontSize(12)
                .fontColor($r('app.color.text_secondary'))
                .margin({ top: 4 })
              Text(`状态: ${domain.上架状态}`)
                .fontSize(11)
                .fontColor(domain.上架状态 === '上架' ? $r('app.color.success_color') : $r('app.color.error_color'))
                .margin({ top: 2 })
            }
            .width('100%')
            .padding(12)
            .backgroundColor($r('app.color.card_background'))
            .borderRadius(8)
            .onClick(() => {
              RouterUtil.push(RouteName.DOMAIN_TREE, { domainId: domain.领域标识 });
            })
          }
        }, (domain: DomainDTO) => domain.领域标识)
      }
      .width('100%')
      .layoutWeight(1)
      .padding({ left: 12, right: 12 })
    }
  }
}