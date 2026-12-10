package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ckq.enums.Status;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识点
 */
@Data
@TableName("knowledge_point")
public class KnowledgePoint {

    /** 知识点标识 */
    @TableId(type = IdType.INPUT)
    private String knowledgePointId;

    /** 知识点标题 */
    private String title;

    /** 所属领域标识 */
    private String domainId;

    /** 所属课程标识（可空） */
    private String courseId;

    /** 所属主题标识（可空） */
    private String topicId;

    /** 知识内容正文 */
    private String content;

    /** 核心概念标签（JSON 数组字符串） */
    private String conceptTags;

    /** 关联知识点标识列表（JSON 数组字符串） */
    private String relatedKnowledgePointIds;

    /** 上架状态 */
    private Status status;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}