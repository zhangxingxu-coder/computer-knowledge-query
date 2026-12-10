package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程章节树节点（FR-02.3）
 * 字段名遵循 design.md 6.2.2 类型安全定义（中文字段名）
 */
@Data
public class CourseChapterNode {

    @JsonProperty("章节标识")
    private String chapterId;
    @JsonProperty("章节标题")
    private String title;
    @JsonProperty("层级")
    private Integer level;
    @JsonProperty("章节内容")
    private String content;
    @JsonProperty("子章节")
    private List<CourseChapterNode> children;
}