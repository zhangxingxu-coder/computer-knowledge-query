import { KnowledgePointRefDTO } from './KnowledgePointRefDTO';

/**
 * 知识主题树节点
 * 字段名严格与后端 @JsonProperty 中文字段名一致（KnowledgeTopicNode.java）
 * design.md §6.2.5
 */
export interface KnowledgeTopicNode {
  主题标识: string;
  主题名称: string;
  层级: number;
  子主题: KnowledgeTopicNode[];
  知识点: KnowledgePointRefDTO[];
}