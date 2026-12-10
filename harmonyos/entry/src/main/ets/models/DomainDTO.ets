/**
 * 领域 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（DomainDTO.java）
 * design.md §6.2.1
 */
export interface DomainDTO {
  领域标识: string;
  领域名称: string;
  领域描述: string;
  领域排序: number;
  上架状态: string;
}

/**
 * 领域分页响应
 */
export interface DomainPageResult {
  total: number;
  list: DomainDTO[];
}