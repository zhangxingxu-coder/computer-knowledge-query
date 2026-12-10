package com.ckq.common.exception;

/**
 * 认证异常（401）：未登录、token 无效、会话过期
 */
public class AuthenticationException extends BusinessException {

    public AuthenticationException(String message) {
        super("401", message);
    }
}