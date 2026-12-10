package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 搜索结果 DTO（FR-04.1/FR-04.4）
 * 字段名遵循 design.md 6.3 类型安全定义：total、list 为英文（design.md 6.3 明确），
 * 高亮关键词为中文；suggest 为新增字段（NFR-04.3 向后兼容），无前端中文字段名对应，保留英文。
 */
@Data
public class SearchResultDTO {

    private Long total;
    private List<SearchResultItem> list;
    @JsonProperty("高亮关键词")
    private String highlightKeyword;
    private SuggestResult suggest;
}