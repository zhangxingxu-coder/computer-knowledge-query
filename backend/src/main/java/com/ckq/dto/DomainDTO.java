package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 领域 DTO
 * 字段名遵循 design.md 6.3 DomainTypeScript 接口定义（中文字段名）
 */
@Data
public class DomainDTO {

    @JsonProperty("领域标识")
    private String domainId;
    @JsonProperty("领域名称")
    private String domainName;
    @JsonProperty("领域描述")
    private String description;
    @JsonProperty("领域排序")
    private Integer sortOrder;
    @JsonProperty("上架状态")
    private String status;
}