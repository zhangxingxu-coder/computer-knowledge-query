package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 专业 DTO
 * 字段名遵循 design.md 6.3 类型安全定义（中文字段名）
 */
@Data
public class MajorDTO {

    @JsonProperty("专业标识")
    private String majorId;
    @JsonProperty("专业名称")
    private String majorName;
    @JsonProperty("专业描述")
    private String description;
    @JsonProperty("专业排序")
    private Integer sortOrder;
}