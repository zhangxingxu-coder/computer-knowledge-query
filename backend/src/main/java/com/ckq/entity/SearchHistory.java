package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 搜索历史
 */
@Data
@TableName("search_history")
public class SearchHistory {

    /** 记录标识 */
    @TableId(type = IdType.INPUT)
    private String recordId;

    /** 用户标识（可空） */
    private String userId;

    /** 关键词 */
    private String keyword;

    /** 搜索时间 */
    @TableField("searched_at")
    private LocalDateTime searchedAt;
}