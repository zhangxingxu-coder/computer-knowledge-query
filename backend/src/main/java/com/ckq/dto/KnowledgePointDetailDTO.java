package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 知识点详情 DTO（FR-01.3/FR-01.4/FR-01.5）
 * 含面包屑路径与关联知识点列表
 * 字段名遵循 design.md 6.3 类型安全定义（中文字段名）
 */
@Data
public class KnowledgePointDetailDTO {

    @JsonProperty("知识点标识")
    private String knowledgePointId;
    @JsonProperty("知识点标题")
    private String title;
    @JsonProperty("所属领域标识")
    private String domainId;
    @JsonProperty("所属领域名称")
    private String domainName;
    @JsonProperty("所属课程标识")
    private String courseId;
    @JsonProperty("知识内容正文")
    private String content;
    @JsonProperty("核心概念标签")
    private List<String> conceptTags;
    @JsonProperty("面包屑路径")
    private List<BreadcrumbItem> breadcrumbPath;
    @JsonProperty("关联知识点列表")
    private List<KnowledgePointRefDTO> relatedKnowledgePoints;
}