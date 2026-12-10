package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 登录响应（FR-05.1）
 * 字段名遵循 design.md 6.2.5 类型安全定义（中文字段名）
 */
@Data
public class LoginResponse {

    private String token;
    @JsonProperty("用户标识")
    private String userId;
    @JsonProperty("角色")
    private String role;

    public LoginResponse() {
    }

    public LoginResponse(String token, String userId, String role) {
        this.token = token;
        this.userId = userId;
        this.role = role;
    }
}