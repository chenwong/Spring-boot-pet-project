package com.example.demo.model.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品项DTO
 */
@Data
@Builder
public class OrderItemDTO {
    private String itemId;
    private Long productId;
    private Long skuId;
    private String productName;
    private String productImage;
    private String skuDesc;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private BigDecimal discountAmount;
}
