package com.ckq.common;

import lombok.Data;

/**
 * 统一错误响应结构 { code, message, details }（design.md 6.1）
 */
@Data
public class ErrorResponse {

    private String code;
    private String message;
    private Object details;

    public ErrorResponse() {
    }

    public ErrorResponse(String code, String message, Object details) {
        this.code = code;
        this.message = message;
        this.details = details;
    }

    public static ErrorResponse of(String code, String message, Object details) {
        return new ErrorResponse(code, message, details);
    }
}