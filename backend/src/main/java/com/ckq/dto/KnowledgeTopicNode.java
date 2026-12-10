package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 知识主题树节点（FR-01.2）
 * 字段名遵循 design.md 6.2.1 类型安全定义（中文字段名）
 */
@Data
public class KnowledgeTopicNode {

    @JsonProperty("主题标识")
    private String topicId;
    @JsonProperty("主题名称")
    private String topicName;
    @JsonProperty("层级")
    private Integer level;
    @JsonProperty("子主题")
    private List<KnowledgeTopicNode> children;
    @JsonProperty("知识点")
    private List<KnowledgePointRefDTO> knowledgePoints;
}