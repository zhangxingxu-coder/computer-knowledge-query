package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 阅读进度（同一用户同一著作唯一记录）
 */
@Data
@TableName("reading_progress")
public class ReadingProgress {

    /** 记录标识 */
    @TableId(type = IdType.INPUT)
    private String recordId;

    /** 用户标识 */
    private String userId;

    /** 著作标识 */
    private String bookId;

    /** 最后章节标识 */
    private String lastChapterId;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}