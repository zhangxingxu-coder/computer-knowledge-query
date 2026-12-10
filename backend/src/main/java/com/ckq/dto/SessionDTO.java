package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 会话状态 DTO
 * 字段名遵循 design.md 6.2.5 类型安全定义（中文字段名）
 */
@Data
public class SessionDTO {

    @JsonProperty("用户标识")
    private String userId;
    @JsonProperty("角色")
    private String role;
    @JsonProperty("状态")
    private String status;
}