/**
 * 搜索结果项
 * 字段名严格与后端 @JsonProperty 中文字段名一致（SearchResultItem.java）
 * design.md §6.2.10
 */
export interface SearchResultItem {
  内容类型: string;
  标识: string;
  标题: string;
  摘要: string;
  高亮片段: string;
  领域标识: string;
  相关度评分: number;
}

/**
 * 相关领域 DTO
 * 字段名与后端 RelatedDomainDTO.java 一致（domainId/domainName 英文，无 @JsonProperty）
 */
export interface RelatedDomainDTO {
  domainId: string;
  domainName: string;
}

/**
 * 搜索推荐结果
 * 字段名与后端 SuggestResult.java 一致（hotKeywords/relatedDomains 英文，无 @JsonProperty）
 */
export interface SuggestResult {
  hotKeywords: string[];
  relatedDomains: RelatedDomainDTO[];
}

/**
 * 搜索结果 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（SearchResultDTO.java）
 * total/list/suggest 为英文字段（无 @JsonProperty）
 * design.md §6.2.10
 */
export interface SearchResultDTO {
  total: number;
  list: SearchResultItem[];
  高亮关键词: string;
  suggest: SuggestResult | null;
}