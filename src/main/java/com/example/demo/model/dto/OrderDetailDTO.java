package com.example.demo.model.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情DTO
 */
@Data
@Builder
public class OrderDetailDTO {

    // 基础信息
    private String orderId;
    private String orderNo;
    private Long userId;
    private Long merchantId;
    private Integer status;
    private String statusDesc;

    // 金额信息
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal shippingFee;
    private BigDecimal payableAmount;
    private BigDecimal paidAmount;

    // 商品信息
    private List<OrderItemDTO> items;
    private int totalQuantity;

    // 地址信息
    private AddressDTO shippingAddress;
    private AddressDTO billingAddress;

    // 支付信息
    private PaymentDTO payment;

    // 物流信息
    private ShippingDTO shipping;

    // 时间信息
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime shippedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;

    // 其他
    private String remark;
    private String source;
}
