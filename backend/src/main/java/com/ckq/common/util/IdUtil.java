package com.ckq.common.util;

import java.util.UUID;

/**
 * ID 生成工具
 */
public final class IdUtil {

    private IdUtil() {
    }

    /**
     * 生成唯一标识（去掉 UUID 连字符，全大写）
     */
    public static String generateId() {
        return UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }
}