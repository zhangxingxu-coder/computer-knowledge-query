/**
 * 课程内检索结果 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（CourseSearchResultDTO.java）
 * courseId/domainId 无 @JsonProperty，JSON 字段名为英文
 * design.md §6.2.11
 */
export interface CourseSearchResultDTO {
  内容类型: string;
  标识: string;
  标题: string;
  摘要: string;
  高亮片段: string;
  courseId: string;
  domainId: string;
  相关度评分: number;
}

/**
 * 课程内检索分页响应
 */
export interface CourseSearchResultPageResult {
  total: number;
  list: CourseSearchResultDTO[];
}