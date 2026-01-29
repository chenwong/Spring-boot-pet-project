package com.example.demo.service;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 批量权限判定结果（值对象）
 */
@Getter
@ToString
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class BatchPermissionResult {

    /* ==================== 原始数据 ==================== */

    private final Map<String, OrderPermission> result; // key: orderId

    /* ==================== 快速索引 ==================== */

    private final Set<String> allowedOrderIds;     // 允许访问
    private final Set<String> deniedOrderIds;      // 拒绝访问
    private final Set<String> maskedOrderIds;      // 需要脱敏
    private final Set<String> auditOrderIds;       // 需要审计

    /* ==================== 统计 ==================== */

    private final int total;
    private final int allowedCount;
    private final int deniedCount;
    private final int maskedCount;
    private final int auditCount;

    /* ==================== 工厂 ==================== */

    public static BatchPermissionResult of(Map<String, OrderPermission> raw) {
        if (raw == null || raw.isEmpty()) {
            return empty();
        }

        Set<String> allowed = new LinkedHashSet<>();
        Set<String> denied  = new LinkedHashSet<>();
        Set<String> masked  = new LinkedHashSet<>();
        Set<String> audit   = new LinkedHashSet<>();

        raw.forEach((orderId, perm) -> {
            if (perm.isAllowed()) {
                allowed.add(orderId);
                if (perm.requiresMasking()) masked.add(orderId);
                if (perm.isAuditRequired()) audit.add(orderId);
            } else {
                denied.add(orderId);
            }
        });

        int total   = raw.size();
        int allowedCount = allowed.size();
        int deniedCount  = denied.size();
        int maskedCount  = masked.size();
        int auditCount   = audit.size();

        return new BatchPermissionResult(
                Collections.unmodifiableMap(raw),
                Collections.unmodifiableSet(allowed),
                Collections.unmodifiableSet(denied),
                Collections.unmodifiableSet(masked),
                Collections.unmodifiableSet(audit),
                total, allowedCount, deniedCount, maskedCount, auditCount);
    }

    public static BatchPermissionResult empty() {
        return new BatchPermissionResult(
                Map.of(), Set.of(), Set.of(), Set.of(), Set.of(),
                0, 0, 0, 0, 0);
    }

    /* ==================== 业务行为 ==================== */

    public OrderPermission getPermission(String orderId) {
        return result.getOrDefault(orderId, OrderPermission.deny("未参与判定"));
    }

    public boolean isAllowed(String orderId) {
        return allowedOrderIds.contains(orderId);
    }

    public boolean isDenied(String orderId) {
        return deniedOrderIds.contains(orderId);
    }

    public boolean needsMask(String orderId) {
        return maskedOrderIds.contains(orderId);
    }

    public boolean needsAudit(String orderId) {
        return auditOrderIds.contains(orderId);
    }

    /* ==================== 批量工具 ==================== */

    public List<String> filterAllowed(List<String> orderIds) {
        return orderIds.stream()
                .filter(allowedOrderIds::contains)
                .collect(Collectors.toList());
    }

    public List<String> filterDenied(List<String> orderIds) {
        return orderIds.stream()
                .filter(deniedOrderIds::contains)
                .collect(Collectors.toList());
    }

    /* ==================== 视图 ==================== */

    public BatchPermissionView toView() {
        return new BatchPermissionView(
                total, allowedCount, deniedCount, maskedCount, auditCount);
    }

    /* ==================== 值对象相等性 ==================== */

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BatchPermissionResult)) return false;
        BatchPermissionResult that = (BatchPermissionResult) o;
        return result.equals(that.result);
    }

    @Override
    public int hashCode() {
        return result.hashCode();
    }
}
