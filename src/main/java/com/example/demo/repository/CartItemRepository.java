package com.example.demo.repository;

import com.example.demo.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserId(Long userId);

    @Modifying          // 写操作必须加
    @Transactional      // 同样必须加
    @Query("DELETE FROM CartItem c WHERE c.userId = :userId")
    void deleteAllByUserId(Long userId);


    // ==================== 核心方法：根据用户ID和商品ID查询 ====================

    Optional<CartItem> findByUserIdAndSkuId(Long userId, Long skuId);

    /**
     * 根据用户ID、商品ID和SKU ID查询（更精确）
     * 用于：同商品不同规格的情况
     */
    Optional<CartItem> findByUserIdAndProductIdAndSkuId(Long userId, Long productId, Long skuId);

    // ==================== 其他常用方法 ====================

    /**
     * 查询用户的所有购物车项
     */
    List<CartItem> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 查询用户选中的购物车项
     */
    List<CartItem> findByUserIdAndSelectedTrue(Long userId);

    /**
     * 查询用户有效的购物车项
     */
    List<CartItem> findByUserIdAndValidTrue(Long userId);

    /**
     * 统计用户购物车商品数量
     */
    @Query("SELECT COUNT(DISTINCT c.skuId) FROM CartItem c WHERE c.userId = :userId")
    long countByUserId(Long userId);

    /**
     * 统计用户购物车商品种类数
     */
    @Query("SELECT COUNT(DISTINCT ci.productId) FROM CartItem ci WHERE ci.userId = :userId")
    long countProductTypesByUserId(@Param("userId") Long userId);

    /**
     * 删除用户的所有购物车项
     */
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.userId = :userId")
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 批量删除
     */
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.id IN :ids AND ci.userId = :userId")
    int deleteByIdsAndUserId(@Param("ids") List<Long> ids, @Param("userId") Long userId);

    /**
     * 更新数量
     */
    @Modifying
    @Query("UPDATE CartItem ci SET ci.quantity = :quantity, ci.updateTime = CURRENT_TIMESTAMP WHERE ci.id = :id")
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    /**
     * 切换选中状态
     */
    @Modifying
    @Query("UPDATE CartItem ci SET ci.selected = :selected WHERE ci.id = :id AND ci.userId = :userId")
    int updateSelected(@Param("id") Long id, @Param("userId") Long userId, @Param("selected") Boolean selected);

    /**
     * 全选/取消全选
     */
    @Modifying
    @Query("UPDATE CartItem ci SET ci.selected = :selected WHERE ci.userId = :userId")
    int updateAllSelected(@Param("userId") Long userId, @Param("selected") Boolean selected);

    /**
     * 判断是否存在
     */
    boolean existsByUserIdAndProductId(Long userId, Long productId);

    boolean existsByUserIdAndProductIdAndSkuId(Long userId, Long productId, Long skuId);
}
