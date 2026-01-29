package com.example.demo.model;

import jakarta.persistence.*;
        import lombok.*;
        import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "order")
@EqualsAndHashCode(exclude = "order")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联订单（多对一）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * 商品ID
     */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /**
     * 商品名称（快照，下单时的名称）
     */
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    /**
     * 商品主图URL（快照）
     */
    @Column(name = "product_image", length = 500)
    private String productImage;

    /**
     * 商品SKU ID
     */
    @Column(name = "sku_id")
    private Long skuId;

    /**
     * SKU规格描述（快照），如：颜色:红色;尺码:XL
     */
    @Column(name = "sku_spec", length = 200)
    private String skuSpec;

    /**
     * 下单时单价
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * 购买数量
     */
    @Column(nullable = false)
    private Integer quantity;

    /**
     * 小计金额（price * quantity）
     */
    @Column(name = "sub_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal subTotal;

    /**
     * 实际支付金额（扣除优惠后）
     */
    @Column(name = "real_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal realAmount = BigDecimal.ZERO;

    /**
     * 优惠分摊金额
     */
    @Column(name = "discount_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    // ==================== 售后相关 ====================
    /**
     * 是否已评价
     */
    @Column(name = "is_reviewed")
    @Builder.Default
    private Boolean reviewed = false;

    /**
     * 评价ID
     */
    @Column(name = "review_id")
    private Long reviewId;

    /**
     * 退款状态：NONE, APPLYING, REFUNDING, REFUNDED
     */
    @Column(name = "refund_status", length = 20)
    @Builder.Default
    private RefundStatus refundStatus = RefundStatus.NONE;

    /**
     * 退款金额
     */
    @Column(name = "refund_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal refundAmount = BigDecimal.ZERO;

    // ==================== 时间戳 ====================
    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    // ==================== 退款状态枚举 ====================
    public enum RefundStatus {
        NONE("无退款"),
        APPLYING("申请中"),
        APPROVED("已同意"),
        REFUNDING("退款中"),
        REFUNDED("已退款"),
        REJECTED("已拒绝");

        private final String description;

        RefundStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // ==================== 业务方法 ====================

    /**
     * 计算小计金额
     */
    @PrePersist
    @PreUpdate
    public void calculateSubTotal() {
        if (this.price != null && this.quantity != null) {
            this.subTotal = this.price.multiply(BigDecimal.valueOf(this.quantity));
        }
        // 如果没有设置实际支付金额，默认为小计金额
        if (this.realAmount == null || this.realAmount.compareTo(BigDecimal.ZERO) == 0) {
            this.realAmount = this.subTotal;
        }
    }

    /**
     * 计算优惠后的实际支付金额
     */
    public void applyDiscount(BigDecimal itemDiscount) {
        this.discountAmount = itemDiscount;
        this.realAmount = this.subTotal.subtract(itemDiscount);
        if (this.realAmount.compareTo(BigDecimal.ZERO) < 0) {
            this.realAmount = BigDecimal.ZERO;
        }
    }

    /**
     * 申请退款
     */
    public void applyRefund() {
        if (this.refundStatus != RefundStatus.NONE) {
            throw new IllegalStateException("当前状态不允许申请退款");
        }
        this.refundStatus = RefundStatus.APPLYING;
    }

    /**
     * 同意退款
     */
    public void approveRefund() {
        if (this.refundStatus != RefundStatus.APPLYING) {
            throw new IllegalStateException("当前状态不允许同意退款");
        }
        this.refundStatus = RefundStatus.APPROVED;
    }

    /**
     * 完成退款
     */
    public void completeRefund(BigDecimal amount) {
        if (this.refundStatus != RefundStatus.APPROVED && this.refundStatus != RefundStatus.REFUNDING) {
            throw new IllegalStateException("当前状态不允许完成退款");
        }
        this.refundAmount = amount;
        this.refundStatus = RefundStatus.REFUNDED;
    }

    /**
     * 标记已评价
     */
    public void markReviewed(Long reviewId) {
        this.reviewed = true;
        this.reviewId = reviewId;
    }

    /**
     * 获取商品规格数组
     */
    public String[] getSpecArray() {
        if (this.skuSpec == null || this.skuSpec.isEmpty()) {
            return new String[0];
        }
        return this.skuSpec.split(";");
    }
}
