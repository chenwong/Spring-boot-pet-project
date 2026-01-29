package com.example.demo.exception;

import lombok.Getter;

/**
 * 订单领域异常基类
 */
@Getter
public abstract class OrderDomainException extends RuntimeException {

    private final String errorCode;
    private final String errorMessage;
    private final long timestamp;

    protected OrderDomainException(String errorCode, String errorMessage) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.timestamp = System.currentTimeMillis();
    }

    protected OrderDomainException(String errorCode, String errorMessage, Throwable cause) {
        super(errorMessage, cause);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.timestamp = System.currentTimeMillis();
    }
}
