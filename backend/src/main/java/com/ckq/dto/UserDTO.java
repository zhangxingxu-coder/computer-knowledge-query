package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 用户 DTO（不含密码哈希，NFR-03.2 安全约束）
 * 字段名遵循 design.md 6.3 类型安全定义（中文字段名）
 */
@Data
public class UserDTO {

    @JsonProperty("用户标识")
    private String userId;
    @JsonProperty("账号")
    private String username;
    @JsonProperty("角色")
    private String role;
    @JsonProperty("状态")
    private String status;
    @JsonProperty("创建时间")
    private String createdAt;
}