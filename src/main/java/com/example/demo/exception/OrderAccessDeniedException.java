package com.example.demo.exception;

import lombok.Getter;

/**
 * 订单访问权限拒绝异常
 */
@Getter
public class OrderAccessDeniedException extends OrderDomainException {

    private static final String ERROR_CODE = "ORDER_ACCESS_DENIED";

    private final String orderId;
    private final String reason;

    public OrderAccessDeniedException(String orderId, String reason) {
        super(ERROR_CODE, String.format("无权访问订单[%s]: %s", orderId, reason));
        this.orderId = orderId;
        this.reason = reason;
    }
}
