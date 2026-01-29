package com.example.demo.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单创建请求 DTO
 */
@Data
public class OrderCreateRequest {

    /**
     * 收货地址 ID
     */
    @NotNull(message = "收货地址不能为空")
    private Long addressId;

    /**
     * 订单商品项列表
     */
    @NotEmpty(message = "订单商品不能为空")
    @Valid
    private List<OrderItemRequest> items;

    /**
     * 优惠券码（可选）
     */
    private String couponCode;

    /**
     * 积分使用数量（可选）
     */
    @Min(value = 0, message = "积分数不能为负数")
    private Integer usePoints = 0;

    /**
     * 运费（可选，默认 0）
     */
    @DecimalMin(value = "0.00", message = "运费不能为负数")
    private BigDecimal shippingFee = BigDecimal.ZERO;

    /**
     * 订单备注（可选）
     */
    @Size(max = 500, message = "备注长度不能超过500字符")
    private String remark;

    /**
     * 发票信息（可选）
     */
    @Valid
    private InvoiceRequest invoice;

    /**
     * 订单来源：WEB, APP, MINI_PROGRAM 等
     */
    @NotBlank(message = "订单来源不能为空")
    @Pattern(regexp = "WEB|APP|MINI_PROGRAM|H5", message = "订单来源格式不正确")
    private String source = "WEB";

    // ==================== 内部类：订单项请求 ====================

    /**
     * 订单商品项请求
     */
    @Data
    public static class OrderItemRequest {

        /**
         * 商品 SKU ID
         */
        @NotNull(message = "商品SKU不能为空")
        private Long skuId;

        /**
         * 购买数量
         */
        @NotNull(message = "购买数量不能为空")
        @Min(value = 1, message = "购买数量至少为1")
        @Max(value = 999, message = "单次购买数量不能超过999")
        private Integer quantity;

        /**
         * 购物车项 ID（如果从购物车创建，可选）
         */
        private Long cartItemId;
    }

    // ==================== 内部类：发票请求 ====================

    /**
     * 发票信息请求
     */
    @Data
    public static class InvoiceRequest {

        /**
         * 发票类型：PERSONAL（个人）, COMPANY（企业）
         */
        @NotBlank(message = "发票类型不能为空")
        @Pattern(regexp = "PERSONAL|COMPANY", message = "发票类型格式不正确")
        private String type;

        /**
         * 发票抬头
         */
        @NotBlank(message = "发票抬头不能为空")
        @Size(max = 100, message = "发票抬头长度不能超过100字符")
        private String title;

        /**
         * 税号（企业发票必填）
         */
        @Size(max = 20, message = "税号长度不能超过20字符")
        private String taxNumber;

        /**
         * 发票内容
         */
        @Size(max = 200, message = "发票内容长度不能超过200字符")
        private String content = "商品明细";

        /**
         * 收票人邮箱（可选）
         */
        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "邮箱长度不能超过100字符")
        private String email;
    }
}
