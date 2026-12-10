package com.ckq.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 阅读进度更新请求（FR-03.5）
 */
@Data
public class ReadingProgressUpdateRequest {

    @NotBlank(message = "最后章节标识不能为空")
    private String lastChapterId;
}