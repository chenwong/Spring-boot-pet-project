package com.example.demo.controller;

import com.example.demo.exception.BusinessException;
import com.example.demo.model.dto.ApiResponse;
import com.example.demo.model.dto.CreateOrderDTO;
import com.example.demo.model.dto.OrderDetailResponse;
import com.example.demo.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:3000}")
public class OrderController {

    private final OrderService orderService;
    //创建订单
    @PostMapping("/create")
    public Map<String,Object> createOrder(@RequestBody CreateOrderDTO dto,
                                          HttpSession session){
        Long userId = (Long) session.getAttribute("userId");
        if(userId==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        String orderNo = orderService.createOrder(userId, dto.getAmount()); // 落库并生成订单号
        return Map.of("code", 200,
                "orderNo", orderNo,
                "amount",  dto.getAmount());
    }

    /**
     * 获取订单详情（对应前端 loadOrderData）
     * GET /api/orders/{orderId}
     */
    @GetMapping("/{orderId}")
    public ApiResponse<OrderDetailResponse> getOrderDetail(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String orderId,
            @RequestHeader(value = "X-Request-ID", required = false) String requestId) {

        String currentUserId = userDetails != null ? userDetails.getUsername() : null;
        String traceId = requestId != null ? requestId : generateTraceId();

        log.info("[{}] 获取订单详情, orderId: {}, userId: {}", traceId, orderId, currentUserId);

        try {
            // 参数校验
            if (orderId == null || orderId.trim().isEmpty()) {
                throw new BusinessException(400, "订单号不能为空");
            }

//            // 查询订单
//            OrderDetailResponse orderDetail = orderQueryService.getOrderDetail(orderId, currentUserId, traceId);

            log.info("[{}] 订单查询成功, orderId: {}", traceId, orderId);
           //return ApiResponse.success("查询成功", "ok");
            return ApiResponse.error("error");

        } catch (BusinessException e) {
            log.warn("[{}] 业务异常, orderId: {}, code: {}, message: {}",
                    traceId, orderId, e.getCode(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("[{}] 系统异常, orderId: {}", traceId, orderId, e);
            throw new BusinessException(500, "系统繁忙，请稍后重试");
        }
    }

    /**
     * 获取订单支付状态（轮询用）
     * GET /api/orders/{orderId}/status
     */
    @GetMapping("/{orderId}/status")
    public ApiResponse<OrderStatusResponse> getOrderStatus(
            @PathVariable String orderId) {

//        OrderStatusResponse status = orderQueryService.getOrderStatus(orderId);
//        return ApiResponse.success(status);
        return ApiResponse.error("error");

    }

    private String generateTraceId() {
        return "req_" + System.currentTimeMillis();
    }

    // 内部响应类
    public record OrderStatusResponse(
            String orderId,
            String status,
            boolean isPaid,
            boolean isExpired,
            LocalDateTime expireTime
    ) {}
}