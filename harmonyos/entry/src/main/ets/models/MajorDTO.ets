/**
 * 专业 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（MajorDTO.java）
 * design.md §6.2.2
 */
export interface MajorDTO {
  专业标识: string;
  专业名称: string;
  专业描述: string;
  专业排序: number;
}

/**
 * 专业分页响应
 */
export interface MajorPageResult {
  total: number;
  list: MajorDTO[];
}