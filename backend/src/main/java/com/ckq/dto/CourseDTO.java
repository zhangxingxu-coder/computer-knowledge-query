package com.ckq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 课程 DTO
 * 字段名遵循 design.md 6.3 类型安全定义（中文字段名）
 */
@Data
public class CourseDTO {

    @JsonProperty("课程标识")
    private String courseId;
    @JsonProperty("课程名称")
    private String courseName;
    @JsonProperty("所属专业标识")
    private String majorId;
    @JsonProperty("课程描述")
    private String description;
    @JsonProperty("课程排序")
    private Integer sortOrder;
}