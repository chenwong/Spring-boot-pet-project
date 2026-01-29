package com.example.demo.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;

/**
 * 订单ID值对象
 */
@Getter
@EqualsAndHashCode
public final class OrderId implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String value;

    private OrderId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("订单ID不能为空");
        }
        this.value = value;
    }

    /**
     * 工厂方法创建OrderId
     */
    public static OrderId of(String value) {
        return new OrderId(value);
    }

    /**
     * 从Long类型创建（用于数据库自增ID场景）
     */
    public static OrderId of(Long value) {
        return new OrderId(String.valueOf(value));
    }

    @Override
    public String toString() {
        return value;
    }
}
