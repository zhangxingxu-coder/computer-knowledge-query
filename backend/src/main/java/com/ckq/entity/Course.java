package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 课程
 */
@Data
@TableName("course")
public class Course {

    /** 课程标识 */
    @TableId(type = IdType.INPUT)
    private String courseId;

    /** 课程名称 */
    private String courseName;

    /** 所属专业标识 */
    private String majorId;

    /** 课程描述 */
    private String description;

    /** 课程排序 */
    private Integer sortOrder;
}