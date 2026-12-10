/**
 * 课程章节树节点
 * 字段名严格与后端 @JsonProperty 中文字段名一致（CourseChapterNode.java）
 * design.md §6.2.6
 */
export interface CourseChapterNode {
  章节标识: string;
  章节标题: string;
  层级: number;
  章节内容: string;
  子章节: CourseChapterNode[];
}