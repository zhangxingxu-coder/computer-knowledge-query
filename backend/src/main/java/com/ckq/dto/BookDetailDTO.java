package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 著作详情 DTO（FR-03.2）：著作信息 + 目录树
 * 字段名遵循 design.md 6.2.3/6.3 类型安全定义（中文字段名）
 */
@Data
public class BookDetailDTO {

    @JsonProperty("著作标识")
    private String bookId;
    @JsonProperty("书名")
    private String title;
    @JsonProperty("作者")
    private String author;
    @JsonProperty("简介")
    private String summary;
    @JsonProperty("领域分类标识")
    private String domainId;
    @JsonProperty("领域分类名称")
    private String domainName;
    @JsonProperty("封面图标识")
    private String coverImageId;
    @JsonProperty("上架状态")
    private String status;
    @JsonProperty("目录树")
    private List<BookChapterNode> catalogTree;
}