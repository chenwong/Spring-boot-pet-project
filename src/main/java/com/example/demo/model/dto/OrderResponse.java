package com.example.demo.model.dto;

import com.example.demo.model.Order;
import com.example.demo.model.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {

    private String orderId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private Order.PayMethod payMethod;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
    private LocalDateTime expireTime;
    private AddressResponse address;
    private List<OrderItemResponse> items;

    @Data
    @Builder
    public static class AddressResponse {
        private String name;
        private String phone;
        private String detail;
    }

    @Data
    @Builder
    public static class OrderItemResponse {
        private String productName;
        private String spec;
        private BigDecimal price;
        private Integer quantity;
        private String imageUrl;
    }
}