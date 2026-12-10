package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 阅读进度 DTO（FR-03.5）
 * 字段名遵循 design.md 6.2.3/6.3 类型安全定义（中文字段名）
 */
@Data
public class ReadingProgressDTO {

    @JsonProperty("记录标识")
    private String recordId;
    @JsonProperty("用户标识")
    private String userId;
    @JsonProperty("著作标识")
    private String bookId;
    @JsonProperty("最后章节标识")
    private String lastChapterId;
    @JsonProperty("更新时间")
    private String updatedAt;
}