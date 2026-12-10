package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 著作章节
 */
@Data
@TableName("book_chapter")
public class BookChapter {

    /** 章节标识 */
    @TableId(type = IdType.INPUT)
    private String chapterId;

    /** 所属著作标识 */
    private String bookId;

    /** 章节标题 */
    private String title;

    /** 章节层级 */
    private Integer level;

    /** 父章节标识（可空） */
    private String parentChapterId;

    /** 章节正文 */
    private String content;

    /** 章节排序 */
    @TableField("sort_order")
    private Integer sortOrder;
}