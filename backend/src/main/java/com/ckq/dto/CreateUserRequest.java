package com.ckq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建用户请求（FR-05 用户管理）
 */
@Data
public class CreateUserRequest {

    @NotBlank(message = "账号不能为空")
    @Size(min = 4, max = 30, message = "账号长度需在 4-30 字符之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "角色不能为空")
    private String role;
}