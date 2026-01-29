package com.example.demo.model.enums;

import lombok.Getter;

import java.util.EnumSet;
import java.util.Set;

/**
 * 数据范围类型（内部定义，避免循环依赖）
 */
@Getter
public enum DataScopeType {
    SELF("仅自己"),
    SHOP("店铺范围"),
    ASSIGNED("分配范围"),
    BUSINESS_LINE("业务线范围"),
    ALL("全部数据");

    private final String description;

    DataScopeType(String description) {
        this.description = description;
    }
}
