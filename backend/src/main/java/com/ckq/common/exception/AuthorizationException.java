package com.ckq.common.exception;

/**
 * 权限异常（403）：越权访问
 */
public class AuthorizationException extends BusinessException {

    public AuthorizationException(String message) {
        super("403", message);
    }
}