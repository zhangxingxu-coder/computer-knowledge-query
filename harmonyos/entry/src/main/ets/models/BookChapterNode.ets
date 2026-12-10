/**
 * 著作章节树节点
 * 字段名严格与后端 @JsonProperty 中文字段名一致（BookChapterNode.java）
 * design.md §6.2.7
 */
export interface BookChapterNode {
  章节标识: string;
  章节标题: string;
  层级: number;
  子章节: BookChapterNode[];
}