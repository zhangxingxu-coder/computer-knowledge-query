/**
 * 知识点引用 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（KnowledgePointRefDTO.java）
 * design.md §6.2.4
 */
export interface KnowledgePointRefDTO {
  知识点标识: string;
  知识点标题: string;
  所属领域标识: string;
  所属领域名称: string;
}