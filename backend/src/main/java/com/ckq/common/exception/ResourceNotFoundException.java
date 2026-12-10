package com.ckq.common.exception;

/**
 * 资源不存在异常（404）
 * 领域/专业/著作/章节/知识点/用户不存在时抛出
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super("404", message);
    }
}