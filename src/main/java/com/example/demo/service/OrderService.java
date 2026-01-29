package com.example.demo.service;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.example.demo.model.dto.OrderCreateRequest;
import com.example.demo.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import com.example.demo.model.Order;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final Snowflake snowflake = IdUtil.getSnowflake(1, 1); // hutool 工具类

    /**
     * 创建订单并返回订单号（雪花 ID）
     */
    @Transactional
    public String createOrder(Long userId, BigDecimal amount) {
        // 1. 生成订单号
        String orderNo = String.valueOf(snowflake.nextId());

        // 2. 组装实体
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(amount);

        // 3. 落库
        orderRepository.save(order);

        // 4. 返回订单号
        return orderNo;
    }

    @Transactional
    public void markOrderAsPaid(String orderNo) {
        int rows = orderRepository.updateStatusToPaid(orderNo);
        if (rows == 0) {
            throw new RuntimeException("订单状态已更新或订单不存在");
        }
        // 后续可发事件、加积分、清购物车……
    }

}