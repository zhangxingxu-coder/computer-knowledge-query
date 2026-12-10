package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 著作章节树节点（FR-03.2/FR-03.4 目录树）
 * 字段名遵循 design.md 6.2.3 类型安全定义（中文字段名）
 */
@Data
public class BookChapterNode {

    @JsonProperty("章节标识")
    private String chapterId;
    @JsonProperty("章节标题")
    private String title;
    @JsonProperty("层级")
    private Integer level;
    @JsonProperty("子章节")
    private List<BookChapterNode> children;
}