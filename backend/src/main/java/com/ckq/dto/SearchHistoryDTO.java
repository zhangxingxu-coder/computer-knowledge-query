package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 搜索历史 DTO（FR-04.8）
 * 字段名遵循 design.md 6.2.4 类型安全定义（中文字段名）
 */
@Data
public class SearchHistoryDTO {

    @JsonProperty("记录标识")
    private String recordId;
    @JsonProperty("用户标识")
    private String userId;
    @JsonProperty("关键词")
    private String keyword;
    @JsonProperty("搜索时间")
    private String searchedAt;
}