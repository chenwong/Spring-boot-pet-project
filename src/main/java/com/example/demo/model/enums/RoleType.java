package com.example.demo.model.enums;

import com.example.demo.model.DataScope;
import lombok.Getter;

import java.util.EnumSet;
import java.util.Set;

/**
 * 角色类型枚举
 */
@Getter
public enum RoleType {

    // ==================== C端用户 ====================

    CUSTOMER(
            "普通客户",
            0,
            EnumSet.of(Permission.ORDER_VIEW_OWN),
            DataScope.ScopeType.SELF,
            null,
            false
    ),

    VIP_CUSTOMER(
            "VIP客户",
            1,
            EnumSet.of(Permission.ORDER_VIEW_OWN, Permission.ORDER_PRIORITY_SERVICE),
            DataScope.ScopeType.SELF,
            null,
            false
    ),

    // ==================== B端商家 ====================

    MERCHANT(
            "商家",
            10,
            EnumSet.of(
                    Permission.ORDER_VIEW_SHOP,
                    Permission.ORDER_SHIP,
                    Permission.ORDER_REFUND_APPROVE,
                    Permission.PRODUCT_MANAGE,
                    Permission.SHOP_DATA_VIEW
            ),
            DataScope.ScopeType.MERCHANT,
            null,
            false
    ),

    MERCHANT_STAFF(
            "商家员工",
            11,
            EnumSet.of(
                    Permission.ORDER_VIEW_SHOP,
                    Permission.ORDER_REPLY,
                    Permission.ORDER_SHIP
            ),
            DataScope.ScopeType.SHOP,
            EnumSet.of(DataMaskType.PHONE, DataMaskType.ADDRESS),
            true
    ),

    // ==================== 平台运营 ====================

    CUSTOMER_SERVICE(
            "客服",
            20,
            EnumSet.of(
                    Permission.ORDER_VIEW_ASSIGNED,
                    Permission.ORDER_REPLY,
                    Permission.ORDER_REFUND_APPROVE,
                    Permission.USER_CONTACT
            ),
            DataScope.ScopeType.BUSINESS_LINE,
            EnumSet.of(DataMaskType.PHONE, DataMaskType.ADDRESS, DataMaskType.EMAIL),
            true
    ),

    SENIOR_CS(
            "高级客服",
            21,
            EnumSet.of(
                    Permission.ORDER_VIEW_BUSINESS_LINE,
                    Permission.ORDER_REPLY,
                    Permission.ORDER_REFUND_APPROVE,
                    Permission.ORDER_CANCEL,
                    Permission.USER_CONTACT
            ),
            DataScope.ScopeType.BUSINESS_LINE,
            EnumSet.of(DataMaskType.PHONE, DataMaskType.ADDRESS),
            true
    ),

    OPERATOR(
            "运营",
            30,
            EnumSet.of(
                    Permission.ORDER_VIEW_BUSINESS_LINE,
                    Permission.ACTIVITY_MANAGE,
                    Permission.DATA_EXPORT,
                    Permission.SHOP_AUDIT
            ),
            DataScope.ScopeType.BUSINESS_LINE,
            EnumSet.of(DataMaskType.PHONE, DataMaskType.EMAIL),
            true
    ),

    RISK_CONTROLLER(
            "风控",
            40,
            EnumSet.of(
                    Permission.ORDER_VIEW_ALL,
                    Permission.ORDER_RISK_MARK,
                    Permission.ORDER_FREEZE,
                    Permission.USER_RESTRICT
            ),
            DataScope.ScopeType.ALL,
            EnumSet.of(DataMaskType.BANK_CARD),
            true
    ),

    // ==================== 平台管理 ====================

    AUDITOR(
            "审计",
            50,
            EnumSet.of(
                    Permission.ORDER_VIEW_ALL,
                    Permission.DATA_EXPORT,
                    Permission.LOG_VIEW
            ),
            DataScope.ScopeType.ALL,
            null,
            true
    ),

    PLATFORM_ADMIN(
            "平台管理员",
            90,
            EnumSet.of(
                    Permission.ORDER_VIEW_ALL,
                    Permission.ORDER_MODIFY,
                    Permission.ORDER_CANCEL,
                    Permission.ORDER_REFUND_FORCE,
                    Permission.USER_MANAGE,
                    Permission.SHOP_MANAGE,
                    Permission.SYSTEM_CONFIG
            ),
            DataScope.ScopeType.ALL,
            null,
            false
    ),

    SUPER_ADMIN(
            "超级管理员",
            99,
            EnumSet.allOf(Permission.class),
            DataScope.ScopeType.ALL,
            null,
            false
    );

    // ==================== 字段定义 ====================

    private final String displayName;
    private final int level;
    private final Set<Permission> defaultPermissions;
    private final DataScope.ScopeType defaultDataScope;
    private final Set<DataMaskType> maskTypes;
    private final boolean auditRequired;

    RoleType(String displayName,
             int level,
             Set<Permission> defaultPermissions,
             DataScope.ScopeType defaultDataScope,
             Set<DataMaskType> maskTypes,
             boolean auditRequired) {
        this.displayName = displayName;
        this.level = level;
        this.defaultPermissions = defaultPermissions;
        this.defaultDataScope = defaultDataScope;
        this.maskTypes = maskTypes;
        this.auditRequired = auditRequired;
    }

    // ==================== 业务方法 ====================

    public boolean existsByPermissionsContaining(Permission permission) {
        return defaultPermissions.contains(permission) ||
                defaultPermissions.contains(Permission.ALL);
    }

    public boolean hasAnyPermission(Permission... permissions) {
        for (Permission p : permissions) {
            if (existsByPermissionsContaining(p)) return true;
        }
        return false;
    }

    public boolean hasAllPermissions(Permission... permissions) {
        for (Permission p : permissions) {
            if (!existsByPermissionsContaining(p)) return false;
        }
        return true;
    }

    public boolean canManage(RoleType other) {
        return this.level > other.level;
    }

    public Set<DataMaskType> getMaskTypes() {
        return maskTypes != null ? EnumSet.copyOf(maskTypes) : EnumSet.noneOf(DataMaskType.class);
    }

    public boolean requiresMasking() {
        return maskTypes != null && !maskTypes.isEmpty();
    }

    public static RoleType byLevel(int level) {
        for (RoleType type : values()) {
            if (type.level == level) return type;
        }
        return CUSTOMER;
    }

    public static Set<RoleType> adminRoles() {
        return EnumSet.of(PLATFORM_ADMIN, SUPER_ADMIN, AUDITOR, RISK_CONTROLLER);
    }

    public static Set<RoleType> csRoles() {
        return EnumSet.of(CUSTOMER_SERVICE, SENIOR_CS);
    }

    public static Set<RoleType> merchantRoles() {
        return EnumSet.of(MERCHANT, MERCHANT_STAFF);
    }

    // ==================== 内部枚举定义 ====================

    public enum Permission {
        ALL("*"),

        ORDER_VIEW_OWN("查看自己的订单"),
        ORDER_VIEW_SHOP("查看店铺订单"),
        ORDER_VIEW_ASSIGNED("查看分配的订单"),
        ORDER_VIEW_BUSINESS_LINE("查看业务线订单"),
        ORDER_VIEW_ALL("查看所有订单"),

        ORDER_CREATE("创建订单"),
        ORDER_MODIFY("修改订单"),
        ORDER_CANCEL("取消订单"),
        ORDER_SHIP("发货"),
        ORDER_REPLY("回复订单"),

        ORDER_REFUND_APPROVE("审批退款"),
        ORDER_REFUND_FORCE("强制退款"),

        ORDER_RISK_MARK("标记风险"),
        ORDER_FREEZE("冻结订单"),

        USER_CONTACT("联系用户"),
        USER_MANAGE("管理用户"),
        USER_RESTRICT("限制用户"),

        PRODUCT_MANAGE("管理商品"),
        SHOP_MANAGE("管理店铺"),
        SHOP_AUDIT("审核店铺"),
        SHOP_DATA_VIEW("查看店铺数据"),

        ACTIVITY_MANAGE("管理活动"),
        DATA_EXPORT("导出数据"),

        SYSTEM_CONFIG("系统配置"),
        LOG_VIEW("查看日志"),

        ORDER_PRIORITY_SERVICE("优先客服");

        private final String description;

        Permission(String description) {
            this.description = description;
        }
    }

    public enum DataMaskType {
        PHONE("手机号"),
        EMAIL("邮箱"),
        ADDRESS("地址"),
        ID_CARD("身份证"),
        BANK_CARD("银行卡"),
        FULL_NAME("姓名"),
        PRICE_DETAIL("价格明细");

        private final String displayName;

        DataMaskType(String displayName) {
            this.displayName = displayName;
        }
    }
}