package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 课程内检索结果 DTO（FR-02.4）
 * 字段名遵循 design.md 6.2.2 类型安全定义（中文字段名）；
 * courseId/domainId 无前端中文字段名对应，保留英文。
 */
@Data
public class CourseSearchResultDTO {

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
    private String courseId;
    private String domainId;
    @JsonProperty("相关度评分")
    private Float score;
}