package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审计日志（只追加不可删改，NFR-03.4）
 * 字段名遵循 design.md 6.2.6 类型安全定义（中文字段名）；
 * operatorId/operationType 无前端中文字段名对应，保留英文。
 */
@Data
@TableName("audit_log")
public class AuditLog {

    /** 记录标识 */
    @TableId(type = IdType.INPUT)
    @JsonProperty("记录标识")
    private String logId;

    /** 操作人标识 */
    private String operatorId;

    /** 操作人名称 */
    @JsonProperty("操作人")
    private String operatorName;

    /** 操作类型 */
    private String operationType;

    /** 操作内容 */
    @JsonProperty("操作内容")
    private String operationContent;

    /** IP 地址 */
    @JsonProperty("IP")
    private String ipAddress;

    /** 操作时间 */
    @TableField("operated_at")
    @JsonProperty("操作时间")
    private LocalDateTime operatedAt;
}