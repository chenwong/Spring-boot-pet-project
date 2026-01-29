package com.example.demo.model.enums;

import lombok.Getter;

@Getter
public enum PaymentStatus {
    UNPAID("未支付"),
    PAID("已支付"),
    PARTIAL("部分支付"),
    REFUNDING("退款中"),
    REFUNDED("已退款");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }
}