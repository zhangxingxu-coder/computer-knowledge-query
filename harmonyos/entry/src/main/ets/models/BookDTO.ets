/**
 * 著作 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（BookDTO.java）
 * design.md §6.2.7
 */
export interface BookDTO {
  著作标识: string;
  书名: string;
  作者: string;
  简介: string;
  领域分类标识: string;
  领域分类名称: string;
  封面图标识: string | null;
  上架状态: string;
  创建时间: string;
}

/**
 * 著作分页响应
 */
export interface BookPageResult {
  total: number;
  list: BookDTO[];
}