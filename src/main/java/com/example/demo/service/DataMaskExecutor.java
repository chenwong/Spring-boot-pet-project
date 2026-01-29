package com.example.demo.service;

/**
 * 数据脱敏执行器（领域服务）
 */
public interface DataMaskExecutor {

    /**
     * 按类型脱敏单个值
     */
    String mask(String value, OrderPermission.DataMaskType type);

    /**
     * 对 DTO 就地脱敏（支持嵌套）
     */
    <T> T maskObject(T dto, Iterable<OrderPermission.DataMaskType> maskTypes);
}
