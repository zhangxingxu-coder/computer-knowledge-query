package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 阅读进度更新响应（记录标识）
 * 字段名遵循 design.md 6.2.3 类型安全定义（中文字段名）
 */
@Data
public class ReadingProgressUpdateResponse {

    @JsonProperty("记录标识")
    private String recordId;

    public ReadingProgressUpdateResponse() {
    }

    public ReadingProgressUpdateResponse(String recordId) {
        this.recordId = recordId;
    }
}