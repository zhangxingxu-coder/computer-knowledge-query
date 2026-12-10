/**
 * 阅读进度 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（ReadingProgressDTO.java）
 * design.md §6.2.9
 */
export interface ReadingProgressDTO {
  记录标识: string;
  用户标识: string;
  著作标识: string;
  最后章节标识: string;
  更新时间: string;
}

/**
 * 阅读进度更新请求
 * 字段名与后端 ReadingProgressUpdateRequest.java 一致（lastChapterId 英文，无 @JsonProperty）
 */
export interface ReadingProgressUpdateRequest {
  lastChapterId: string;
}

/**
 * 阅读进度更新响应
 * 字段名与后端 @JsonProperty 中文字段名一致（ReadingProgressUpdateResponse.java）
 */
export interface ReadingProgressUpdateResponse {
  记录标识: string;
}