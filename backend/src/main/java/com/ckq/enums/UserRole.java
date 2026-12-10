package com.ckq.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 用户角色枚举
 */
public enum UserRole {

    学习者("学习者"),
    教师("教师"),
    内容管理员("内容管理员"),
    系统管理员("系统管理员");

    @EnumValue
    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}