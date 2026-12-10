package com.ckq.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 著作章节创建 DTO（FR-06 章节录入）
 */
@Data
public class BookChapterCreateDTO {

    @NotBlank(message = "章节标题不能为空")
    @Size(max = 200, message = "章节标题长度不能超过 200 字符")
    private String title;

    @NotNull(message = "章节层级不能为空")
    @Min(value = 1, message = "章节层级必须≥1")
    private Integer level;

    private String parentChapterId;

    @NotBlank(message = "章节正文不能为空")
    @Size(max = 100000, message = "章节正文长度不能超过 100000 字符")
    private String content;

    @NotNull(message = "章节排序不能为空")
    private Integer sortOrder;
}