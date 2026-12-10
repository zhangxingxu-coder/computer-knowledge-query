package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 知识点引用 DTO（用于关联推荐、树节点）
 * 字段名遵循 design.md 6.3 类型安全定义（中文字段名）
 */
@Data
public class KnowledgePointRefDTO {

    @JsonProperty("知识点标识")
    private String knowledgePointId;
    @JsonProperty("知识点标题")
    private String title;
    @JsonProperty("所属领域标识")
    private String domainId;
    @JsonProperty("所属领域名称")
    private String domainName;
}