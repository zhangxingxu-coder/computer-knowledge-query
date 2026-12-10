import { BreadcrumbItem } from './BreadcrumbItem';

/**
 * 章节内容 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（ChapterContentDTO.java）
 * 注意：bookId 无 @JsonProperty，JSON 字段名为英文 "bookId"
 * design.md §6.2.8
 */
export interface ChapterContentDTO {
  章节标识: string;
  bookId: string;
  章节标题: string;
  正文HTML: string;
  高亮片段: string[];
  面包屑: BreadcrumbItem[];
}