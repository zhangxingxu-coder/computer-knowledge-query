package com.ckq.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 用户状态枚举
 */
public enum UserStatus {

    启用("启用"),
    禁用("禁用");

    @EnumValue
    private final String value;

    UserStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}