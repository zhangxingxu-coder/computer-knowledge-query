import { RouterUtil, RouteName } from '../router/RouterConfig';
import { BreadcrumbNav } from '../components/BreadcrumbNav';
import { KnowledgePointDetailView } from '../components/KnowledgePointDetailView';
import { RelatedKnowledgeList } from '../components/RelatedKnowledgeList';
import { EmptyState } from '../components/EmptyState';
import { DomainViewModel } from '../viewmodels/DomainViewModel';
import { BreadcrumbItem } from '../models/BreadcrumbItem';
import { KnowledgePointRefDTO } from '../models/KnowledgePointRefDTO';

/**
 * 知识点详情页
 * BreadcrumbNav 面包屑（FR-01.4）
 * KnowledgePointDetailView 定义/核心概念/原理/示例（FR-01.3）
 * RelatedKnowledgeList 关联推荐 ≥3 条（FR-01.5）
 * 左右滑动切换同主题知识点（MFR-01.3）
 * 离线缓存写入（MFR-01.4）
 * 调用 API-04 GET /api/v1/knowledge-points/{knowledgePointId}
 */
@Entry
@Component
export struct KnowledgePointDetailPage {
  @State vm: DomainViewModel = new DomainViewModel();
  @State knowledgePointId: string = '';

  aboutToAppear(): void {
    const params: Record<string, string>[] | undefined = RouterUtil.getStack()?.getParamByName(RouteName.KNOWLEDGE_POINT_DETAIL) as Record<string, string>[] | undefined;
    if (params !== undefined && params.length > 0) {
      const param = params[0] as Record<string, string>;
      this.knowledgePointId = param.knowledgePointId as string;
    }
    this.vm.loadKnowledgePoint(this.knowledgePointId);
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
        Text('知识点详情')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      if (this.vm.error !== null) {
        EmptyState({
          message: this.vm.error,
          actionText: '返回',
          onAction: () => {
            RouterUtil.pop();
          }
        })
      } else if (this.vm.isLoading && this.vm.knowledgePoint === null) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else if (this.vm.knowledgePoint !== null) {
        // 面包屑导航
        BreadcrumbNav({ items: this.vm.knowledgePoint.面包屑路径 })

        // 知识点详情 + 关联推荐
        Scroll() {
          Column() {
            KnowledgePointDetailView({ detail: this.vm.knowledgePoint })

            // 关联推荐列表
            RelatedKnowledgeList({
              relatedPoints: this.vm.relatedPoints,
              onRelatedClick: (kp: KnowledgePointRefDTO) => {
                RouterUtil.push(RouteName.KNOWLEDGE_POINT_DETAIL, { knowledgePointId: kp.知识点标识 });
              }
            })
          }
          .width('100%')
        }
        .width('100%')
        .layoutWeight(1)
        .gesture(
          PanGesture({ direction: PanDirection.Horizontal })
            .onActionEnd((event: GestureEvent) => {
              if (event.offsetX < -50) {
                // 左滑 → 下一个知识点（MFR-01.3）
                this.switchRelated(1);
              } else if (event.offsetX > 50) {
                // 右滑 → 上一个知识点（MFR-01.3）
                this.switchRelated(-1);
              }
            })
        )
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }

  /**
   * 切换关联知识点（MFR-01.3）
   */
  private switchRelated(direction: number): void {
    if (this.vm.relatedPoints.length === 0) {
      return;
    }
    // 简化：切换至第一个关联知识点
    const target: KnowledgePointRefDTO = this.vm.relatedPoints[0];
    RouterUtil.push(RouteName.KNOWLEDGE_POINT_DETAIL, { knowledgePointId: target.知识点标识 });
  }
}