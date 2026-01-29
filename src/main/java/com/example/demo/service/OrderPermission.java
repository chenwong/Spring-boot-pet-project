package com.example.demo.service;

import lombok.Getter;
import lombok.ToString;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * 订单权限值对象
 * 封装订单访问权限的决策结果和访问限制
 */
@Getter
@ToString
public final class OrderPermission {

    // ==================== 权限决策结果 ====================

    private final boolean allowed;
    private final DenyReason denyReason;
    private final AccessLevel accessLevel;
    private final Set<DataMaskType> maskTypes;
    private final boolean auditRequired;
    private final String permissionSource;

    // ==================== 构造函数 ====================

    private OrderPermission(Builder builder) {
        this.allowed = builder.allowed;
        this.denyReason = builder.denyReason;
        this.accessLevel = builder.accessLevel;
        this.maskTypes = EnumSet.copyOf(builder.maskTypes);
        this.auditRequired = builder.auditRequired;
        this.permissionSource = builder.permissionSource;
    }

    // ==================== 工厂方法 ====================

    /**
     * 允许完全访问
     */
    public static OrderPermission allow() {
        return new Builder()
                .allowed(true)
                .accessLevel(AccessLevel.FULL)
                .permissionSource("OWNER")
                .build();
    }

    /**
     * 允许访问，但需脱敏
     */
    public static OrderPermission allowWithMask(DataMaskType... maskTypes) {
        return new Builder()
                .allowed(true)
                .accessLevel(AccessLevel.MASKED)
                .maskTypes(maskTypes)
                .auditRequired(true)
                .permissionSource("AUTHORIZED_ROLE")
                .build();
    }

    /**
     * 允许只读访问（客服场景）
     */
    public static OrderPermission allowReadOnly(Set<DataMaskType> maskTypes) {
        return new Builder()
                .allowed(true)
                .accessLevel(AccessLevel.READ_ONLY)
                .maskTypes(maskTypes)
                .auditRequired(true)
                .permissionSource("CUSTOMER_SERVICE")
                .build();
    }

    /**
     * 拒绝访问
     */
    public static OrderPermission deny(String reason) {
        return new Builder()
                .allowed(false)
                .denyReason(new DenyReason(reason, DenySeverity.HIGH))
                .accessLevel(AccessLevel.NONE)
                .permissionSource("DENIED")
                .build();
    }

    /**
     * 拒绝访问（带严重级别）
     */
    public static OrderPermission deny(String reason, DenySeverity severity) {
        return new Builder()
                .allowed(false)
                .denyReason(new DenyReason(reason, severity))
                .accessLevel(AccessLevel.NONE)
                .permissionSource("DENIED")
                .build();
    }

    // ==================== 业务方法 ====================

    /**
     * 检查是否允许特定操作
     */
    public boolean canPerform(OrderAction action) {
        if (!allowed) return false;
        return accessLevel.supports(action);
    }

    /**
     * 检查字段是否需要脱敏
     */
    public boolean shouldMask(DataMaskType type) {
        return maskTypes.contains(type);
    }

    /**
     * 是否需要数据脱敏
     */
    public boolean requiresMasking() {
        return maskTypes != null && !maskTypes.isEmpty();
    }
    /**
     * 获取脱敏后的权限视图
     */
    public PermissionView toView() {
        return new PermissionView(
                allowed,
                accessLevel,
                maskTypes,
                auditRequired
        );
    }

    /**
     * 合并权限（取最宽松或最严格的策略）
     */
    public OrderPermission merge(OrderPermission other, MergeStrategy strategy) {
        if (strategy == MergeStrategy.MOST_PERMISSIVE) {
            return this.allowed && other.allowed ?
                    (this.accessLevel.ordinal() > other.accessLevel.ordinal() ? this : other) :
                    (this.allowed ? this : other);
        } else {
            // MOST_RESTRICTIVE
            return !this.allowed || !other.allowed ?
                    (this.allowed ? other : this) :
                    (this.accessLevel.ordinal() < other.accessLevel.ordinal() ? this : other);
        }
    }

    // ==================== 内部类 ====================

    @Getter
    public enum AccessLevel {
        NONE(0, EnumSet.noneOf(OrderAction.class)),
        READ_ONLY(1, EnumSet.of(OrderAction.VIEW)),
        MASKED(2, EnumSet.of(OrderAction.VIEW, OrderAction.EXPORT)),
        FULL(3, EnumSet.of(OrderAction.VIEW, OrderAction.EXPORT, OrderAction.MODIFY, OrderAction.CANCEL, OrderAction.REFUND));

        private final int level;
        private final Set<OrderAction> allowedActions;

        AccessLevel(int level, Set<OrderAction> allowedActions) {
            this.level = level;
            this.allowedActions = allowedActions;
        }

        public boolean supports(OrderAction action) {
            return allowedActions.contains(action);
        }
    }

    @Getter
    public enum OrderAction {
        VIEW,           // 查看
        EXPORT,         // 导出
        MODIFY,         // 修改
        CANCEL,         // 取消
        REFUND,         // 退款
        DELETE          // 删除（软删）
    }

    @Getter
    public enum DataMaskType {
        PHONE("手机号", "**MASKED**"),
        EMAIL("邮箱", "m***@example.com"),
        ADDRESS("地址", "上海市***区***路"),
        ID_CARD("身份证", "310***********1234"),
        BANK_CARD("银行卡", "6222**** **** **** 8888"),
        FULL_NAME("姓名", "张*"),
        PRICE_DETAIL("价格明细", null);  // null表示动态计算

        private final String displayName;
        private final String maskPattern;

        DataMaskType(String displayName, String maskPattern) {
            this.displayName = displayName;
            this.maskPattern = maskPattern;
        }
    }

    @Getter
    public enum DenySeverity {
        LOW("低风险", "普通权限不足"),
        MEDIUM("中风险", "敏感操作被拒绝"),
        HIGH("高风险", "越权访问尝试"),
        CRITICAL("严重", "疑似攻击行为");

        private final String label;
        private final String description;

        DenySeverity(String label, String description) {
            this.label = label;
            this.description = description;
        }
    }

    @Getter
    public enum MergeStrategy {
        MOST_PERMISSIVE,    // 最宽松（用于内部系统）
        MOST_RESTRICTIVE    // 最严格（默认，用于安全场景）
    }

    @Getter
    @ToString
    public static class DenyReason {
        private final String code;
        private final String message;
        private final DenySeverity severity;
        private final long timestamp;

        public DenyReason(String message, DenySeverity severity) {
            this.code = generateCode(severity);
            this.message = message;
            this.severity = severity;
            this.timestamp = System.currentTimeMillis();
        }

        private String generateCode(DenySeverity severity) {
            return "DENY_" + severity.name() + "_" + System.currentTimeMillis() % 10000;
        }
    }

    /**
     * 权限视图（用于DTO传输）
     */
    public record PermissionView(
            boolean allowed,
            AccessLevel accessLevel,
            Set<DataMaskType> maskTypes,
            boolean auditRequired
    ) {}

    // ==================== Builder ====================

    public static class Builder {
        private boolean allowed = false;
        private DenyReason denyReason;
        private AccessLevel accessLevel = AccessLevel.NONE;
        private Set<DataMaskType> maskTypes = EnumSet.noneOf(DataMaskType.class);
        private boolean auditRequired = false;
        private String permissionSource = "UNKNOWN";

        public Builder allowed(boolean allowed) {
            this.allowed = allowed;
            return this;
        }

        public Builder denyReason(DenyReason denyReason) {
            this.denyReason = denyReason;
            return this;
        }

        public Builder accessLevel(AccessLevel accessLevel) {
            this.accessLevel = accessLevel;
            return this;
        }

        public Builder maskTypes(DataMaskType... types) {
            this.maskTypes = EnumSet.copyOf(Set.of(types));
            return this;
        }

        public Builder maskTypes(Set<DataMaskType> types) {
            this.maskTypes = EnumSet.copyOf(types);
            return this;
        }

        public Builder auditRequired(boolean required) {
            this.auditRequired = required;
            return this;
        }

        public Builder permissionSource(String source) {
            this.permissionSource = source;
            return this;
        }

        public OrderPermission build() {
            // 校验约束
            if (allowed && accessLevel == AccessLevel.NONE) {
                throw new IllegalStateException("Allowed permission must have non-NONE access level");
            }
            if (!allowed && denyReason == null) {
                throw new IllegalStateException("Denied permission must have deny reason");
            }
            return new OrderPermission(this);
        }
    }

    // ==================== equals & hashCode ====================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderPermission that = (OrderPermission) o;
        return allowed == that.allowed &&
                accessLevel == that.accessLevel &&
                Objects.equals(denyReason, that.denyReason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(allowed, accessLevel, denyReason);
    }
}
