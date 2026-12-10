package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 章节内容 DTO（FR-03.3/FR-04.5）
 * 字段名遵循 design.md 6.2.3/6.3 类型安全定义（中文字段名）
 */
@Data
public class ChapterContentDTO {

    @JsonProperty("章节标识")
    private String chapterId;
    private String bookId;
    @JsonProperty("章节标题")
    private String chapterTitle;
    @JsonProperty("正文HTML")
    private String contentHtml;
    @JsonProperty("高亮片段")
    private List<String> highlightFragments;
    @JsonProperty("面包屑")
    private List<BreadcrumbItem> breadcrumb;
}