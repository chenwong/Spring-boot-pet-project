package com.example.demo.repository;

import com.example.demo.model.dto.OrderDetailDTO;
import com.example.demo.model.dto.OrderSummaryDTO;

import java.util.List;
import java.util.concurrent.TimeUnit;

public interface OrderCacheManager {

    /* ---------- 单条详情 ---------- */
    OrderDetailDTO getDetail(String orderId);
    void setDetail(String orderId, OrderDetailDTO dto, long ttl, TimeUnit unit);
    void evictDetail(String orderId);

    /* ---------- 列表缓存（用户维度） ---------- */
    List<OrderSummaryDTO> getUserSummaries(Long userId);
    void setUserSummaries(Long userId, List<OrderSummaryDTO> list, long ttl, TimeUnit unit);
    void evictUserSummaries(Long userId);

    /* ---------- 批量失效（管理后台用） ---------- */
    void evictDetailBatch(List<String> orderIds);

    OrderDetailDTO getOrderDetail(String cacheKey);


}
