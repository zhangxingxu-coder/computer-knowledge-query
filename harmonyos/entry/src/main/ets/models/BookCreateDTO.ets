/**
 * 著作创建 DTO
 * 字段名与后端 BookCreateDTO.java 一致（全英文字段，无 @JsonProperty）
 * design.md §6.2.14
 */
export interface BookCreateDTO {
  title: string;
  author: string;
  summary: string;
  domainId: string;
  coverImageId: string | null;
  status: string;
}

/**
 * 著作章节创建 DTO
 * 字段名与后端 BookChapterCreateDTO.java 一致（全英文字段，无 @JsonProperty）
 * design.md §6.2.14
 */
export interface BookChapterCreateDTO {
  title: string;
  level: number;
  parentChapterId: string | null;
  content: string;
  sortOrder: number;
}

/**
 * 状态更新请求
 * 字段名与后端 StatusUpdateRequest.java 一致（status 英文，无 @JsonProperty）
 * design.md §6.2.14
 */
export interface StatusUpdateRequest {
  status: string;
}