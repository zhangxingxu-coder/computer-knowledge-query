/**
 * 搜索历史 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（SearchHistoryDTO.java）
 * design.md §6.2.10
 */
export interface SearchHistoryDTO {
  记录标识: string;
  用户标识: string;
  关键词: string;
  搜索时间: string;
}

/**
 * 搜索历史列表响应
 * 字段名与后端 SearchHistoryListDTO.java 一致（list 英文，无 @JsonProperty）
 */
export interface SearchHistoryListDTO {
  list: SearchHistoryDTO[];
}