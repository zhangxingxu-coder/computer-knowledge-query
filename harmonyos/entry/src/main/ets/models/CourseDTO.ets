/**
 * 课程 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（CourseDTO.java）
 * design.md §6.2.3
 */
export interface CourseDTO {
  课程标识: string;
  课程名称: string;
  所属专业标识: string;
  课程描述: string;
  课程排序: number;
}

/**
 * 课程分页响应
 */
export interface CoursePageResult {
  total: number;
  list: CourseDTO[];
}