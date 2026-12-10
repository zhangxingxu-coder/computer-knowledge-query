package com.ckq.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 上架状态枚举
 */
public enum Status {

    上架("上架"),
    下架("下架");

    @EnumValue
    private final String value;

    Status(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}