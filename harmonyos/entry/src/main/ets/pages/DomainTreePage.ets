import { RouterUtil, RouteName } from '../router/RouterConfig';
import { KnowledgeTopicTree } from '../components/KnowledgeTopicTree';
import { EmptyState } from '../components/EmptyState';
import { DomainViewModel } from '../viewmodels/DomainViewModel';
import { KnowledgeTopicNode } from '../models/KnowledgeTopicNode';
import { KnowledgePointRefDTO } from '../models/KnowledgePointRefDTO';

/**
 * 领域知识树页
 * KnowledgeTopicTree 可折叠展开/折叠（MFR-01.2）
 * 调用 API-03 GET /api/v1/domains/{domainId}/topics（FR-01.2）
 */
@Entry
@Component
export struct DomainTreePage {
  @State vm: DomainViewModel = new DomainViewModel();
  @State domainId: string = '';
  @State topicTree: KnowledgeTopicNode[] = [];

  aboutToAppear(): void {
    const params: Record<string, string>[] | undefined = RouterUtil.getStack()?.getParamByName(RouteName.DOMAIN_TREE) as Record<string, string>[] | undefined;
    if (params !== undefined && params.length > 0) {
      const param = params[0] as Record<string, string>;
      this.domainId = param.domainId as string;
    }
    this.loadTree();
  }

  private loadTree(): void {
    this.vm.loadTopicTree(this.domainId).then((tree: KnowledgeTopicNode[]) => {
      this.topicTree = tree;
    });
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
        Text('领域知识树')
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
      } else if (this.vm.isLoading && this.topicTree.length === 0) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else {
        KnowledgeTopicTree({
          nodes: this.topicTree,
          expandedTopics: this.vm.expandedTopics,
          onTopicToggle: (topicId: string) => {
            this.vm.toggleTopic(topicId);
          },
          onKnowledgePointClick: (kp: KnowledgePointRefDTO) => {
            RouterUtil.push(RouteName.KNOWLEDGE_POINT_DETAIL, { knowledgePointId: kp.知识点标识 });
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}