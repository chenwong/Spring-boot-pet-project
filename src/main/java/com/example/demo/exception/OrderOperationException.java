package com.example.demo.exception;

/**
 * 订单操作异常
 */
public class OrderOperationException extends OrderDomainException {

    private static final String ERROR_CODE = "ORDER_OPERATION_FAILED";

    public OrderOperationException(String message) {
        super(ERROR_CODE, message);
    }

    public OrderOperationException(String message, Throwable cause) {
        super(ERROR_CODE, message, cause);
    }
}
