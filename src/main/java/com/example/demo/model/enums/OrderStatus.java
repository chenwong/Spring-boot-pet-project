package com.example.demo.model.enums;

import lombok.Getter;

@Getter
public enum OrderStatus {
    PENDING_PAYMENT("待支付", 1),
    PAID("已支付", 2),
    PROCESSING("处理中", 3),
    SHIPPED("已发货", 4),
    RECEIVED("已收货", 5),
    COMPLETED("已完成", 6),
    CANCELLED("已取消", -1),
    REFUNDING("退款中", -2),
    REFUNDED("已退款", -3);

    private final String description;
    private final int code;

    OrderStatus(String description, int code) {
        this.description = description;
        this.code = code;
    }
}
