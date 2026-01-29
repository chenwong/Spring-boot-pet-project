package com.example.demo.repository;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    Optional<Order> findById(String orderId);

    // ==================== 修复：查询有退款申请的订单 ====================

    /**
     * 查询有退款申请的订单（使用枚举类型）
     */
    @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi WHERE oi.refundStatus <> com.example.demo.model.OrderItem.RefundStatus.NONE")
    List<Order> findOrdersWithRefund();

    /**
     * 或者使用参数绑定
     */
    @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi WHERE oi.refundStatus <> :noneStatus")
    List<Order> findOrdersWithRefundParam(@Param("noneStatus") OrderItem.RefundStatus noneStatus);

    // ==================== 其他常用方法 ====================

    Optional<Order> findByOrderNo(String orderNo);

    List<Order> findByUserIdOrderByCreateTimeDesc(Long userId);

    List<Order> findByUserIdAndOrderStatus(Long userId, OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.orderStatus = :status AND o.expireTime < :now")
    List<Order> findExpiredPendingOrders(@Param("status") OrderStatus status, @Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE Order o SET o.orderStatus = 'CANCELLED' WHERE o.orderStatus = 'PENDING_PAYMENT' AND o.expireTime < :now")
    int cancelExpiredOrders(@Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE Order o SET o.orderStatus = 'PAID' WHERE o.orderNo = :orderNo AND o.orderStatus = 'PENDING_PAYMENT'")
    int updateStatusToPaid(@Param("orderNo") String orderNo); // 返回影响行
}