package com.ckq.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 上架状态更新请求（FR-06.3）
 */
@Data
public class StatusUpdateRequest {

    @NotBlank(message = "上架状态不能为空")
    private String status;
}