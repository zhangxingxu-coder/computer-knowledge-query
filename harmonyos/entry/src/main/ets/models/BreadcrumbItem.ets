/**
 * 面包屑路径项
 * 字段名与后端 BreadcrumbItem.java 一致（type/id/name 英文，无 @JsonProperty）
 * design.md §6.2.4
 */
export interface BreadcrumbItem {
  type: string;
  id: string;
  name: string;
}