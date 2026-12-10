import { BookChapterNode } from './BookChapterNode';

/**
 * 著作详情 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（BookDetailDTO.java）
 * design.md §6.2.7
 */
export interface BookDetailDTO {
  著作标识: string;
  书名: string;
  作者: string;
  简介: string;
  领域分类标识: string;
  领域分类名称: string;
  封面图标识: string | null;
  上架状态: string;
  目录树: BookChapterNode[];
}