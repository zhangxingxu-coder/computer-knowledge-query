package com.ckq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 著作创建 DTO（FR-06 著作录入）
 */
@Data
public class BookCreateDTO {

    @NotBlank(message = "书名不能为空")
    @Size(max = 100, message = "书名长度不能超过 100 字符")
    private String title;

    @NotBlank(message = "作者不能为空")
    @Size(max = 100, message = "作者长度不能超过 100 字符")
    private String author;

    @NotBlank(message = "简介不能为空")
    @Size(max = 2000, message = "简介长度不能超过 2000 字符")
    private String summary;

    @NotBlank(message = "领域分类标识不能为空")
    private String domainId;

    private String coverImageId;

    private String status;
}