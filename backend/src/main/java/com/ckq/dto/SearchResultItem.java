package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 搜索结果项（FR-04）
 * 字段名遵循 design.md 6.3 类型安全定义（中文字段名）
 */
@Data
public class SearchResultItem {

    @JsonProperty("内容类型")
    private String contentType;
    @JsonProperty("标识")
    private String id;
    @JsonProperty("标题")
    private String title;
    @JsonProperty("摘要")
    private String summary;
    @JsonProperty("高亮片段")
    private String highlightFragment;
    @JsonProperty("领域标识")
    private String domainId;
    @JsonProperty("相关度评分")
    private Float score;
}