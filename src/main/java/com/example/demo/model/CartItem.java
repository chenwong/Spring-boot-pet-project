package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "cart_items",
        indexes = {
                @Index(name = "idx_user_id", columnList = "user_id"),
                @Index(name = "idx_user_product", columnList = "user_id, product_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 商品ID
     */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /**
     * SKU ID（规格）
     */
    @Column(name = "sku_id")
    private Long skuId;

    /**
     * 商品名称（快照）
     */
    @Column(name = "product_name", length = 200)
    private String productName;

    /**
     * 商品图片（快照）
     */
    @Column(name = "product_image", length = 500)
    private String productImage;

    /**
     * SKU规格描述
     */
    @Column(name = "sku_spec", length = 200)
    private String skuSpec;

    /**
     * 单价（快照）
     */
    @Column(precision = 10, scale = 2)
    private java.math.BigDecimal price;

    /**
     * 数量
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    /**
     * 是否选中（用于结算）
     */
    @Column(name = "is_selected")
    @Builder.Default
    private Boolean selected = true;

    /**
     * 是否有效（商品下架等）
     */
    @Column(name = "is_valid")
    @Builder.Default
    private Boolean valid = true;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
}
