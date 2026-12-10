package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 知识主题
 */
@Data
@TableName("knowledge_topic")
public class KnowledgeTopic {

    /** 主题标识 */
    @TableId(type = IdType.INPUT)
    private String topicId;

    /** 主题名称 */
    private String topicName;

    /** 所属领域标识 */
    private String domainId;

    /** 父主题标识（可空，一级主题） */
    private String parentTopicId;

    /** 层级（≥1） */
    private Integer level;

    /** 排序 */
    @TableField("sort_order")
    private Integer sortOrder;
}