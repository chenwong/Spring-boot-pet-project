package com.example.demo.service;

import com.example.demo.exception.InsufficientStockException;
import com.example.demo.exception.ProductNotFoundException;
import com.example.demo.model.CartItem;
import com.example.demo.model.Product;
import com.example.demo.repository.CartItemRepository;
import com.example.demo.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    @Autowired
    public CartService(CartItemRepository cartItemRepository,
                       ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CartItem addToCart(Long userId, Long skuId, int quantity) {
        // 检查商品是否存在
        Product product = productRepository.findBySkuId(skuId)
                .orElseThrow(() -> new ProductNotFoundException("SKU不存在"));
        // 检查库存
        if (product.getStock() < quantity) {
            throw new InsufficientStockException("库存不足");
        }

        // 查找购物车中是否已有该商品
        Optional<CartItem> cartItemOptional = cartItemRepository
                .findByUserIdAndSkuId(userId, skuId);

        CartItem cartItem;
        if (cartItemOptional.isPresent()) {
            // 更新数量
            cartItem = cartItemOptional.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        } else {
            // 创建新条目
            cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setSkuId(skuId);
            cartItem.setQuantity(quantity);
            cartItem.setProductId(product.getId());
            cartItem.setProductName(product.getName());
            cartItem.setPrice(product.getPrice());

        }

        // 保存到数据库
        return cartItemRepository.save(cartItem);
    }


    public long countItemKinds(Long userId) {
        return cartItemRepository.countByUserId(userId);
    }

    /**
     * 清空当前用户的整个购物车
     */
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteAllByUserId(userId);
    }
}
