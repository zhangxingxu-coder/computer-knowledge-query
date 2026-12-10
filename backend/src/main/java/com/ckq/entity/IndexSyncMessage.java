package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 本地消息表（ES 索引同步，R-01）
 * 内容管理操作在 PostgreSQL 事务内写入本表，异步消费者同步至 Elasticsearch
 */
@Data
@TableName("index_sync_message")
public class IndexSyncMessage {

    /** 消息标识 */
    @TableId(type = IdType.INPUT)
    private String messageId;

    /** 操作类型：INDEX / DELETE / UPDATE */
    private String operationType;

    /** 实体类型：knowledge_point / book_chapter / course_chapter */
    private String entityType;

    /** 实体标识 */
    private String entityId;

    /** 同步载荷（文档 JSON） */
    private String payload;

    /** 同步状态：PENDING / SUCCESS / FAILED */
    private String status;

    /** 重试次数 */
    private Integer retryCount;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}