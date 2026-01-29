package com.example.demo.controller;

import com.example.demo.repository.CartItemRepository;
import com.example.demo.service.CartService;
import com.example.demo.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pay")
@RequiredArgsConstructor
public class PayController {

    private final CartItemRepository cartItemRepository; // 本地 DB 购物车
    private final CartService cartService;
    private final OrderService orderService;
    /**
     * 模拟支付成功回调（真实场景是微信/支付宝后台 POST 过来）
     */
    @PostMapping("/notify")
    public String payNotify(@RequestParam("orderNo") String orderNo,
                            @RequestParam("status") String status,
                            HttpSession session) {

        if (!"SUCCESS".equals(status)) {
            return "fail";          // 支付失败不管
        }

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "fail";

        // 1. 把订单状态改成已支付（业务表自己 update）

        orderService.markOrderAsPaid(orderNo);
        // 2. 清空当前用户购物车
        cartService.clearCart(userId);   // ① DB 方案

        // Redis 方案（二选一）
        // redisTemplate.delete("cart:" + userId);

        return "success";
    }
}