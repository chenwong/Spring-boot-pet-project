package com.example.demo.service;

import com.example.demo.model.Order;
import com.example.demo.model.UserRole;
import com.example.demo.model.enums.RoleType;
import com.example.demo.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderPermissionService {

    private final UserRoleRepository userRoleRepository;
    private final DataMaskExecutor maskExecutor;

    /**
     * 主权限检查入口
     */
    public OrderPermission checkViewPermission(Order order, Long currentUserId) {
        // 1. 所有者检查（最高优先级）
        if (isOwner(order, currentUserId)) {
            return OrderPermission.allow();
        }

        // 2. 获取用户角色
        Optional<UserRole> role = userRoleRepository.findByUserId(currentUserId);

        // 3. 基于角色的权限判定
        return switch (role.get().getType()) {
            case PLATFORM_ADMIN -> checkAdminPermission(order, role.orElse(null));
            case CUSTOMER_SERVICE -> checkCsPermission(order, currentUserId, role.orElse(null));
            case MERCHANT -> checkMerchantPermission(order, currentUserId);
            case OPERATOR -> checkOperatorPermission(order, role.orElse(null));
            case AUDITOR -> checkAuditorPermission(order);
            default -> OrderPermission.deny("无权查看订单", OrderPermission.DenySeverity.HIGH);
        };
    }

    // ==================== 各角色权限逻辑 ====================

    private OrderPermission checkAdminPermission(Order order, UserRole role) {
        // 超级管理员完全访问
        if (role.existsByPermissionsContaining("order:super")) {
            return OrderPermission.allow();
        }
        // 普通管理员需脱敏敏感字段
        return OrderPermission.allowWithMask(
                OrderPermission.DataMaskType.BANK_CARD,
                OrderPermission.DataMaskType.ID_CARD
        );
    }

    private OrderPermission checkCsPermission(Order order, Long csId, UserRole role) {
        // 检查客服是否被分配到此订单
        if (!order.isAssignedTo(csId)) {
            // 检查是否在同业务线且有转接权限
            if (!role.existsByPermissionsContaining("order:transfer") ||
                    !order.isInSameBusinessLine(role.getBusinessLine())) {
                return OrderPermission.deny("客服未分配该订单", OrderPermission.DenySeverity.MEDIUM);
            }
        }

        // 客服只能查看，且需脱敏
        return OrderPermission.allowReadOnly(EnumSet.of(
                OrderPermission.DataMaskType.PHONE,
                OrderPermission.DataMaskType.EMAIL,
                OrderPermission.DataMaskType.ADDRESS,
                OrderPermission.DataMaskType.FULL_NAME,
                OrderPermission.DataMaskType.BANK_CARD
        ));
    }

    private OrderPermission checkMerchantPermission(Order order, Long merchantId) {
        if (!order.getMerchantId().equals(merchantId)) {
            return OrderPermission.deny("商家只能查看自己的订单", OrderPermission.DenySeverity.HIGH);
        }

        // 商家不能看到平台优惠明细
        return OrderPermission.allowWithMask(OrderPermission.DataMaskType.PRICE_DETAIL);
    }

    private OrderPermission checkOperatorPermission(Order order, UserRole role) {
        // 运营人员查看范围受限
        if (!role.hasDataScope(order.getShopId())) {
            return OrderPermission.deny("超出数据权限范围", OrderPermission.DenySeverity.MEDIUM);
        }

        return OrderPermission.allowReadOnly(EnumSet.of(
                OrderPermission.DataMaskType.PHONE,
                OrderPermission.DataMaskType.ADDRESS
        ));
    }

    private OrderPermission checkAuditorPermission(Order order) {
        // 审计人员只读，但能看到所有字段（用于合规检查）
        return new OrderPermission.Builder()
                .allowed(true)
                .accessLevel(OrderPermission.AccessLevel.READ_ONLY)
                .auditRequired(true)
                .permissionSource("AUDITOR")
                .build();
    }

    // ==================== 辅助方法 ====================

    private boolean isOwner(Order order, Long userId) {
        return order.getUserId().equals(userId);
    }

    /**
     * 检查批量操作权限
     */
    public BatchPermissionResult checkBatchPermission(
            List<Order> orders,
            Long currentUserId,
            OrderPermission.OrderAction action) {

        Map<String, OrderPermission> results = new HashMap<>();

        for (Order order : orders) {
            OrderPermission perm = checkViewPermission(order, currentUserId);
            if (!perm.canPerform(action)) {
                perm = OrderPermission.deny(
                        "无权执行操作: " + action,
                        OrderPermission.DenySeverity.MEDIUM
                );
            }
//            results.put(order.getId().getValue(), perm);
        }

        BatchPermissionResult res = BatchPermissionResult.of(results);   // ✅ 正确


        return res;
    }
}
