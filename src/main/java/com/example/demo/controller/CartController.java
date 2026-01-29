package com.example.demo.controller;

import com.example.demo.model.CartItem;
import com.example.demo.repository.CartItemRepository;
import com.example.demo.service.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<Void> add(@RequestBody CartAddRequest req) {
        Long SkuId = Long.parseLong(String.valueOf(req.getSkuId()));
        cartService.addToCart(req.getUserId(), SkuId, req.getQuantity());
        return ResponseEntity.ok().build();
    }

    @Data
    public static class CartAddRequest {
        private Long userId;
        private Long skuId;
        private int quantity;
    }

    private final CartItemRepository repository;

    @GetMapping("/list")
    public List<CartItem> list(@RequestParam Long userId) {
        return repository.findByUserId(userId);
    }

    /**
     * 获取当前登录用户购物车商品种数
     * GET /api/cart/count
     */
    @GetMapping("/count")
    public Map<String, Integer> count(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        //Long userId = 1001L;
        if (userId == null) {
            return Map.of("count", 0);
        }
        System.out.println(cartService.countItemKinds(userId));
        return Map.of("count", Math.toIntExact(cartService.countItemKinds(userId)));
    }
}