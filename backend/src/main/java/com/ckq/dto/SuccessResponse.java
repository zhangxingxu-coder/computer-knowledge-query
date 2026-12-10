package com.ckq.dto;

import lombok.Data;

/**
 * 通用成功响应
 */
@Data
public class SuccessResponse {

    private boolean success;

    public SuccessResponse() {
    }

    public SuccessResponse(boolean success) {
        this.success = success;
    }
}