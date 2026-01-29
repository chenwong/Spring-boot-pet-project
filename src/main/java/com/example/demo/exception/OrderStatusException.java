package com.example.demo.exception;

/**
 * 订单状态异常
 */
public class OrderStatusException extends OrderDomainException {

    private static final String ERROR_CODE = "ORDER_STATUS_ERROR";

    public OrderStatusException(String message) {
        super(ERROR_CODE, message);
    }
}
