package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 创建资源响应（标识）
 * 字段名遵循 design.md 6.2.6 类型安全定义（中文字段名）
 */
@Data
public class IdResponse {

    @JsonProperty("标识")
    private String id;

    public IdResponse() {
    }

    public IdResponse(String id) {
        this.id = id;
    }
}