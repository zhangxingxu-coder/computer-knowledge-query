package com.ckq.common;

import lombok.Data;

import java.util.List;

/**
 * 分页响应统一结构
 */
@Data
public class PageResult<T> {

    private Long total;
    private List<T> list;

    public PageResult() {
    }

    public PageResult(Long total, List<T> list) {
        this.total = total;
        this.list = list;
    }

    public static <T> PageResult<T> of(Long total, List<T> list) {
        return new PageResult<>(total, list);
    }
}