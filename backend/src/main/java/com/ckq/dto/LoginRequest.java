package com.ckq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录请求（FR-05.1/FR-05.4）
 */
@Data
public class LoginRequest {

    @NotBlank(message = "账号不能为空")
    @Size(min = 4, max = 30, message = "账号长度需在 4-30 字符之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}