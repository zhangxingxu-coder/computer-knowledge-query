package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ckq.enums.Status;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 领域
 */
@Data
@TableName("domain")
public class Domain {

    /** 领域标识 */
    @TableId(type = IdType.INPUT)
    private String domainId;

    /** 领域名称 */
    private String domainName;

    /** 领域描述 */
    private String description;

    /** 领域排序 */
    private Integer sortOrder;

    /** 上架状态 */
    private Status status;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}