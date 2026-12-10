import { BreadcrumbItem } from './BreadcrumbItem';
import { KnowledgePointRefDTO } from './KnowledgePointRefDTO';

/**
 * 知识点详情 DTO
 * 字段名严格与后端 @JsonProperty 中文字段名一致（KnowledgePointDetailDTO.java）
 * design.md §6.2.4
 */
export interface KnowledgePointDetailDTO {
  知识点标识: string;
  知识点标题: string;
  所属领域标识: string;
  所属领域名称: string;
  所属课程标识: string | null;
  知识内容正文: string;
  核心概念标签: string[];
  面包屑路径: BreadcrumbItem[];
  关联知识点列表: KnowledgePointRefDTO[];
}