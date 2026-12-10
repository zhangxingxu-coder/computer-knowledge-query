package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ckq.enums.Status;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 著作
 */
@Data
@TableName("book")
public class Book {

    /** 著作标识 */
    @TableId(type = IdType.INPUT)
    private String bookId;

    /** 书名 */
    private String title;

    /** 作者 */
    private String author;

    /** 简介 */
    private String summary;

    /** 领域分类标识 */
    private String domainId;

    /** 封面图标识（可空） */
    private String coverImageId;

    /** 上架状态 */
    private Status status;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;
}