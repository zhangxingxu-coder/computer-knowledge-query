package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 课程章节
 */
@Data
@TableName("course_chapter")
public class CourseChapter {

    /** 章节标识 */
    @TableId(type = IdType.INPUT)
    private String chapterId;

    /** 所属课程标识 */
    private String courseId;

    /** 章节标题 */
    private String title;

    /** 层级（≥1） */
    private Integer level;

    /** 父章节标识（可空） */
    private String parentChapterId;

    /** 章节正文 */
    private String content;

    /** 排序 */
    @TableField("sort_order")
    private Integer sortOrder;
}