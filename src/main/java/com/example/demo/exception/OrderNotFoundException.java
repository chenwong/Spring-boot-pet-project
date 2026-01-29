package com.example.demo.exception;

import lombok.Getter;

/**
 * 订单不存在异常
 */
@Getter
public class OrderNotFoundException extends OrderDomainException {

    private static final String ERROR_CODE = "ORDER_NOT_FOUND";

    private final String orderId;

    public OrderNotFoundException(String orderId) {
        super(ERROR_CODE, "订单不存在: " + orderId);
        this.orderId = orderId;
    }

    public OrderNotFoundException(String orderId, Throwable cause) {
        super(ERROR_CODE, "订单不存在: " + orderId, cause);
        this.orderId = orderId;
    }
}
