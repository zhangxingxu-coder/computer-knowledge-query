/**
 * 知识点创建 DTO
 * 字段名与后端 KnowledgePointCreateDTO.java 一致（全英文字段，无 @JsonProperty）
 * design.md §6.2.14
 */
export interface KnowledgePointCreateDTO {
  title: string;
  domainId: string;
  courseId: string | null;
  topicId: string | null;
  content: string;
  conceptTags: string[];
  relatedKnowledgePointIds: string[];
  status: string;
}

/**
 * 知识点更新 DTO
 * 字段名与后端 KnowledgePointUpdateDTO.java 一致（全英文字段，无 @JsonProperty）
 * design.md §6.2.14
 */
export interface KnowledgePointUpdateDTO {
  title: string;
  domainId: string;
  courseId: string | null;
  topicId: string | null;
  content: string;
  conceptTags: string[];
  relatedKnowledgePointIds: string[];
  status: string;
}