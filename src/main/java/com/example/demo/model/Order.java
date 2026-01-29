package com.example.demo.model;

import com.example.demo.model.enums.OrderStatus;
import com.example.demo.model.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order {

    @Id
    @Column(name = "id", nullable = false)
    private int id;   // 不是 String，不是 Long，是 OrderId

    /**
     * 订单编号：唯一标识，如 ORD20240126123456789
     */
    @Column(name = "order_no", nullable = false, unique = true, length = 20)
    private String orderNo;

    /**
     * 用户ID（外键）
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 订单总金额（商品总价）
     */
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    /**
     * 优惠金额
     */
    @Column(name = "discount_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /**
     * 运费
     */
    @Column(name = "shipping_fee", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal shippingFee = BigDecimal.ZERO;

    /**
     * 应付金额（实际支付金额）
     */
    @Column(name = "pay_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal payAmount;

    // ==================== 收货地址信息 ====================
    @Column(name = "receiver_name", nullable = false, length = 50)
    private String receiverName;

    @Column(name = "receiver_phone", nullable = false, length = 20)
    private String receiverPhone;

    @Column(nullable = false, length = 50)
    private String province;

    @Column(nullable = false, length = 50)
    private String city;

    @Column(nullable = false, length = 50)
    private String district;

    @Column(name = "detail_address", nullable = false, length = 200)
    private String detailAddress;

    @Column(name = "zip_code", length = 10)
    private String zipCode;

    // ==================== 订单状态 ====================
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    @Builder.Default
    private OrderStatus orderStatus = OrderStatus.PENDING_PAYMENT;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    // ==================== 支付信息 ====================
    @Column(name = "payment_method", length = 20)
    private String paymentMethod; // ALIPAY, WECHAT, CREDIT_CARD

    @Column(name = "payment_time",columnDefinition = "datetime")
    private LocalDateTime paymentTime;

    @Column(name = "payment_transaction_id", length = 64)
    private String paymentTransactionId;

    // ==================== 物流信息 ====================
    @Column(name = "shipping_company", length = 50)
    private String shippingCompany;

    @Column(name = "tracking_number", length = 30)
    private String trackingNumber;

    @Column(name = "ship_time",columnDefinition = "datetime")
    private LocalDateTime shipTime;

    @Column(name = "receive_time",columnDefinition = "datetime")
    private LocalDateTime receiveTime;

    // ==================== 时间戳 ====================
    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false,columnDefinition = "datetime")
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false,columnDefinition = "datetime")
    private LocalDateTime updateTime;

    @Column(name = "expire_time",columnDefinition = "datetime")
    private LocalDateTime expireTime; // 订单过期时间

    // ==================== 备注 ====================
    @Column(length = 500)
    private String remark;

    @Column(name = "admin_remark", length = 500)
    private String adminRemark;

    // ==================== 关联关系 ====================
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    // ==================== 业务方法 ====================

    /**
     * 计算应付金额
     */
    public void calculatePayAmount() {
        this.payAmount = this.totalAmount
                .subtract(this.discountAmount)
                .add(this.shippingFee);
        if (this.payAmount.compareTo(BigDecimal.ZERO) < 0) {
            this.payAmount = BigDecimal.ZERO;
        }
    }

    /**
     * 添加订单项
     */
    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
    }

    /**
     * 支付成功
     */
    public void paySuccess(String paymentMethod, String transactionId) {
        this.paymentStatus = PaymentStatus.PAID;
        this.orderStatus = OrderStatus.PAID;
        this.paymentMethod = paymentMethod;
        this.paymentTransactionId = transactionId;
        this.paymentTime = LocalDateTime.now();
    }

    /**
     * 发货
     */
    public void ship(String shippingCompany, String trackingNumber) {
        this.orderStatus = OrderStatus.SHIPPED;
        this.shippingCompany = shippingCompany;
        this.trackingNumber = trackingNumber;
        this.shipTime = LocalDateTime.now();
    }

    /**
     * 确认收货
     */
    public void confirmReceive() {
        this.orderStatus = OrderStatus.RECEIVED;
        this.receiveTime = LocalDateTime.now();
    }

    /**
     * 完成订单
     */
    public void complete() {
        this.orderStatus = OrderStatus.COMPLETED;
    }

    /**
     * 取消订单
     */
    public void cancel() {
        if (this.orderStatus == OrderStatus.PENDING_PAYMENT) {
            this.orderStatus = OrderStatus.CANCELLED;
        }
    }

    @PrePersist
    public void prePersist() {
        if (this.orderNo == null) {
            this.orderNo = generateOrderNo();
        }
        if (this.expireTime == null) {
            this.expireTime = LocalDateTime.now().plusMinutes(30); // 默认30分钟过期
        }
        calculatePayAmount();
    }

    @PreUpdate
    public void preUpdate() {
        calculatePayAmount();
    }

    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis();
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expireTime);
    }


    public enum PayMethod {
        WECHAT, ALIPAY, CARD
    }


    @Column(name = "assigned_cs_ids", length = 500)
    private String assignedCsIds;

    /* ==================== 领域行为 ==================== */

    public boolean isAssignedTo(Long csId) {
        if (csId == null) return false;
        String str = String.join(",", csId.toString());
        return assignedCsIds != null && assignedCsIds.contains(str);
    }

    /* 业务线字段（冗余存储，便于查询与权限判定）*/
    private final String businessLine = "DEFAULT";  // 或任何业务允许值 // 例如 "FOOD", "FASHION", "ELECTRONICS"

    public boolean isInSameBusinessLine(String businessLine) {
        return businessLine != null && businessLine.equals(this.businessLine);
    }

    private Long merchantId;  // 商家主账号
    private Long shopId;      // 店铺（门店/分支）ID

    /* -------------------- 领域行为 -------------------- */

    /** 是否属于指定店铺（权限用）*/
    public boolean belongsToShop(Long shopId) {
        return shopId != null && shopId.equals(this.shopId);
    }

    /** 是否属于指定商家（兼容旧逻辑）*/
    public boolean belongsToMerchant(Long merchantId) {
        return merchantId != null && merchantId.equals(this.merchantId);
    }
}
