package com.example.demo.model.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单摘要DTO（列表页使用）
 */
@Data
@Builder
public class OrderSummaryDTO {
    private String orderId;
    private String orderNo;
    private Integer status;
    private BigDecimal totalAmount;
    private int itemCount;
    private String mainProductImage;
    private LocalDateTime createdAt;
}
