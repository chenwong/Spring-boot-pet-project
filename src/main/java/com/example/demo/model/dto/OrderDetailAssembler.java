package com.example.demo.model.dto;

import com.example.demo.model.Address;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单详情组装器
 * 负责将领域对象转换为DTO
 */
@Component
public class OrderDetailAssembler {

    /**
     * 基础转换（仅订单信息）
     */
    public OrderDetailDTO toDetailDTO(Order order) {
        if (order == null) {
            return null;
        }

        return OrderDetailDTO.builder()
//                .orderId(order.getId().getValue())
                .orderNo(order.getOrderNo())
                .userId(order.getUserId())

                // 金额信息
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount())
                .shippingFee(order.getShippingFee())
                .payableAmount(order.getPayAmount())

                // 商品信息
//                .items(mapItems(order.getOrderItems()))
//                .totalQuantity(calculateTotalQuantity(order.getOrderItems()))

//                // 地址信息
//                .shippingAddress(mapAddress(order.getShippingAddress()))
//                .billingAddress(mapAddress(order.getBillingAddress()))
//
//                // 时间信息
//                .createdAt(order.getCreatedAt())
//                .paidAt(order.getPaidAt())
//                .shippedAt(order.getShippedAt())
//                .completedAt(order.getCompletedAt())
//                .cancelledAt(order.getCancelledAt())
//
//                // 其他
//                .remark(order.getRemark())
//                .source(order.getSource())
                .build();
    }

//    /**
//     * 完整转换（含支付、物流信息）
//     */
//    public OrderDetailDTO toDetailDTO(
//            Order order,
//            PaymentInfo paymentInfo,
//            ShippingInfo shippingInfo,
//            List<ShippingTrack> tracks) {
//
//        OrderDetailDTO dto = toDetailDTO(order);
//
//        if (dto != null) {
//            dto.setPayment(mapPayment(paymentInfo));
//            dto.setShipping(mapShipping(shippingInfo, tracks));
//        }
//
//        return dto;
//    }

//    /**
//     * 摘要转换（列表页使用）
//     */
//    public OrderSummaryDTO toSummaryDTO(Order order) {
//        if (order == null) {
//            return null;
//        }
//
//        return OrderSummaryDTO.builder()
//                .orderId(order.getId().getValue())
//                .orderNo(order.getOrderNo())
//                .status(mapStatus(order.getStatus()))
//                .totalAmount(order.getTotalAmount())
//                .itemCount(order.getItems().size())
//                .mainProductImage(getMainProductImage(order.getItems()))
//                .createdAt(order.getCreatedAt())
//                .build();
//    }

    // ==================== 内部转换方法 ====================

//    private Integer mapStatus(OrderStatus status) {
//        return status != null ? status.ordinal() : null;
//    }

//    private List<OrderItemDTO> mapItems(List<OrderItem> items) {
//        if (items == null) {
//            return List.of();
//        }
//
//        return items.stream()
//                .map(this::mapItem)
//                .collect(Collectors.toList());
//    }

//    private OrderItemDTO mapItem(OrderItem item) {
//        return OrderItemDTO.builder()
//                .itemId(item.getItemId())
//                .productId(item.getProductId())
//                .skuId(item.getSkuId())
//                .productName(item.getProductName())
//                .productImage(item.getProductImage())
//                .skuDesc(item.getSkuDesc())
//                .quantity(item.getQuantity())
//                .unitPrice(item.getUnitPrice())
//                .totalPrice(item.getTotalPrice())
//                .discountAmount(item.getDiscountAmount())
//                .build();
//    }

    private int calculateTotalQuantity(List<OrderItem> items) {
        if (items == null) {
            return 0;
        }
        return items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    private AddressDTO mapAddress(Address address) {
        if (address == null) {
            return null;
        }

        return AddressDTO.builder()
                .province(address.getProvince())
                .city(address.getCity())
                .district(address.getDistrict())
                .detail(address.getDetail())
                .contactName(address.getName())
                .phone(address.getPhone())
                .zipCode(address.getZipCode())
                .fullAddress(formatFullAddress(address))
                .build();
    }

    private String formatFullAddress(Address address) {
        if (address == null) {
            return "";
        }
        return String.format("%s%s%s%s",
                address.getProvince(),
                address.getCity(),
                address.getDistrict(),
                address.getDetail());
    }

//    private PaymentDTO mapPayment(PaymentInfo paymentInfo) {
//        if (paymentInfo == null) {
//            return null;
//        }
//
//        return PaymentDTO.builder()
//                .paymentId(paymentInfo.getPaymentId())
//                .paymentNo(paymentInfo.getPaymentNo())
//                .paymentMethod(paymentInfo.getPaymentMethod())
//                .paymentStatus(paymentInfo.getStatus().name())
//                .paidAmount(paymentInfo.getPaidAmount())
//                .paidTime(paymentInfo.getPaidTime())
//                .build();
//    }

//    private ShippingDTO mapShipping(ShippingInfo shippingInfo, List<ShippingTrack> tracks) {
//        if (shippingInfo == null) {
//            return null;
//        }
//
//        return ShippingDTO.builder()
//                .shippingId(shippingInfo.getShippingId())
//                .trackingNo(shippingInfo.getTrackingNo())
//                .carrier(shippingInfo.getCarrier())
//                .carrierName(shippingInfo.getCarrierName())
//                .status(shippingInfo.getStatus().name())
//                .shippedTime(shippingInfo.getShippedTime())
//                .estimatedArrival(shippingInfo.getEstimatedArrival())
//                .tracks(mapTracks(tracks))
//                .build();
//    }

//    private List<ShippingTrackDTO> mapTracks(List<ShippingTrack> tracks) {
//        if (tracks == null) {
//            return List.of();
//        }
//
//        return tracks.stream()
//                .map(track -> ShippingTrackDTO.builder()
//                        .time(track.getTime())
//                        .status(track.getStatus())
//                        .description(track.getDescription())
//                        .location(track.getLocation())
//                        .operator(track.getOperator())
//                        .build())
//                .collect(Collectors.toList());
//    }

    private String getMainProductImage(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        return items.get(0).getProductImage();
    }
}
