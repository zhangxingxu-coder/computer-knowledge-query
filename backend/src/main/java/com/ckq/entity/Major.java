package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 专业
 */
@Data
@TableName("major")
public class Major {

    /** 专业标识 */
    @TableId(type = IdType.INPUT)
    private String majorId;

    /** 专业名称 */
    private String majorName;

    /** 专业描述 */
    private String description;

    /** 专业排序 */
    private Integer sortOrder;
}