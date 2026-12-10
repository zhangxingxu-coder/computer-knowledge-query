package com.ckq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ckq.enums.UserRole;
import com.ckq.enums.UserStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户（user 为 PostgreSQL 保留字，表名 ck_user）
 */
@Data
@TableName("ck_user")
public class User {

    /** 用户标识 */
    @TableId(type = IdType.INPUT)
    private String userId;

    /** 账号 */
    private String username;

    /** 密码哈希 */
    private String passwordHash;

    /** 角色 */
    private UserRole role;

    /** 状态 */
    private UserStatus status;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;
}