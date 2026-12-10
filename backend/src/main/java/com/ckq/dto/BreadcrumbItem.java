package com.ckq.dto;

import lombok.Data;

/**
 * 面包屑路径项 { 类型, 标识, 名称 }
 */
@Data
public class BreadcrumbItem {

    private String type;
    private String id;
    private String name;

    public BreadcrumbItem() {
    }

    public BreadcrumbItem(String type, String id, String name) {
        this.type = type;
        this.id = id;
        this.name = name;
    }
}