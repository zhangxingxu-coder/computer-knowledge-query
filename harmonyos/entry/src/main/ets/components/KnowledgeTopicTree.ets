import { KnowledgeTopicNode } from '../models/KnowledgeTopicNode';
import { KnowledgePointRefDTO } from '../models/KnowledgePointRefDTO';

/**
 * 知识主题树组件
 * 可折叠树形列表，点击节点展开/折叠子主题，记忆展开/折叠状态（MFR-01.2）
 */
@ComponentV2
export struct KnowledgeTopicTree {
  @Param nodes: KnowledgeTopicNode[] = [];
  @Param expandedTopics: Set<string> = new Set<string>();
  @Event onTopicToggle: (topicId: string) => void = () => {};
  @Event onKnowledgePointClick: (kp: KnowledgePointRefDTO) => void = () => {};

  build() {
    Column() {
      ForEach(this.nodes, (node: KnowledgeTopicNode) => {
        this.TreeNode(node, 0)
      }, (node: KnowledgeTopicNode) => node.主题标识)
    }
    .width('100%')
  }

  @Builder
  TreeNode(node: KnowledgeTopicNode, depth: number) {
    Column() {
      Row() {
        Text(this.expandedTopics.has(node.主题标识) ? '▼' : '▶')
          .fontSize(12)
          .width(24)
          .textAlign(TextAlign.Center)
        Text(node.主题名称)
          .fontSize(15)
          .fontColor($r('app.color.text_primary'))
          .margin({ left: 8 })
      }
      .width('100%')
      .height(44)
      .padding({ left: 12 + depth * 24 })
      .onClick(() => {
        this.onTopicToggle(node.主题标识);
      })

      if (this.expandedTopics.has(node.主题标识)) {
        // 子主题
        ForEach(node.子主题, (child: KnowledgeTopicNode) => {
          this.TreeNode(child, depth + 1)
        }, (child: KnowledgeTopicNode) => child.主题标识)

        // 知识点
        ForEach(node.知识点, (kp: KnowledgePointRefDTO) => {
          Row() {
            Text('•')
              .fontSize(14)
              .width(24 + depth * 24 + 24)
              .textAlign(TextAlign.Center)
            Text(kp.知识点标题)
              .fontSize(14)
              .fontColor($r('app.color.text_secondary'))
          }
          .width('100%')
          .height(40)
          .onClick(() => {
            this.onKnowledgePointClick(kp);
          })
        }, (kp: KnowledgePointRefDTO) => kp.知识点标识)
      }
    }
    .width('100%')
  }
}