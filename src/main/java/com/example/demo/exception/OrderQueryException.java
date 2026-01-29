package com.example.demo.exception;

import lombok.Getter;

/**
 * 订单查询异常
 */
@Getter
public class OrderQueryException extends OrderDomainException {

    private static final String ERROR_CODE = "ORDER_QUERY_FAILED";

    private final String queryType;
    private final String queryParam;

    public OrderQueryException(String message) {
        super(ERROR_CODE, message);
        this.queryType = "UNKNOWN";
        this.queryParam = null;
    }

    public OrderQueryException(String message, Throwable cause) {
        super(ERROR_CODE, message, cause);
        this.queryType = "UNKNOWN";
        this.queryParam = null;
    }

    public OrderQueryException(String queryType, String queryParam, String message) {
        super(ERROR_CODE, String.format("查询失败[%s:%s] - %s", queryType, queryParam, message));
        this.queryType = queryType;
        this.queryParam = queryParam;
    }

    public OrderQueryException(String queryType, String queryParam, Throwable cause) {
        super(ERROR_CODE, String.format("查询失败[%s:%s]", queryType, queryParam), cause);
        this.queryType = queryType;
        this.queryParam = queryParam;
    }
}
