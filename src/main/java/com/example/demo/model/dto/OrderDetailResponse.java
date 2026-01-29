package com.example.demo.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDetailResponse {

    private String orderId;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal actualPay;
    private String payMethod;
    private String payTime;
    private String createTime;
    private String expireTime;
    private Long countdownSeconds;  // 倒计时秒数，前端直接用

    private AddressResponse address;
    private List<OrderItemResponse> items;
    private CouponResponse coupon;

    @Data
    @Builder
    public static class AddressResponse {
        private String name;
        private String phone;
        private String province;
        private String city;
        private String district;
        private String detail;
        private String fullAddress;
    }

    @Data
    @Builder
    public static class OrderItemResponse {
        private String productId;
        private String productName;
        private String spec;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
        private String imageUrl;
    }

    @Data
    @Builder
    public static class CouponResponse {
        private String couponId;
        private BigDecimal discountAmount;
    }
}
