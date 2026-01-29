package com.example.demo.model;

import lombok.Builder;
import lombok.Getter;

import java.util.Collections;
import java.util.Set;

/**
 * 数据权限范围（值对象）
 */
@Getter
@Builder
public class DataScope {
    private final ScopeType type;
    private final Set<Long> shopIds;
    private final Set<Long> merchantIds;
    private final Set<String> businessLines;

    public boolean contains(Long id) {
        if (id == null) return false;

        return switch (type) {
            case ALL -> true;
            case SELF -> false; // 需要外部判断
            case SHOP -> shopIds != null && shopIds.contains(id);
            case MERCHANT -> merchantIds != null && merchantIds.contains(id);
            case BUSINESS_LINE -> false; // 字符串匹配，需要单独方法
        };
    }

    public boolean containsBusinessLine(String line) {
        return type == ScopeType.BUSINESS_LINE &&
                businessLines != null &&
                businessLines.contains(line);
    }

    public static DataScope all() {
        return DataScope.builder()
                .type(ScopeType.ALL)
                .shopIds(Collections.emptySet())
                .merchantIds(Collections.emptySet())
                .businessLines(Collections.emptySet())
                .build();
    }

    public static DataScope self() {
        return DataScope.builder()
                .type(ScopeType.SELF)
                .shopIds(Collections.emptySet())
                .merchantIds(Collections.emptySet())
                .businessLines(Collections.emptySet())
                .build();
    }

    public static DataScope empty() {
        return self();
    }

    public enum ScopeType {
        SELF,       // 仅自己
        SHOP,       // 指定店铺
        MERCHANT,   // 指定商家
        BUSINESS_LINE, // 指定业务线
        ALL         // 全部
    }
}
