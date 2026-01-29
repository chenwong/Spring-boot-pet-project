package com.example.demo.repository;

import com.example.demo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Spring Data JPA自动实现findById方法
    // 可添加自定义查询方法

    // 示例：根据名称模糊查询
    List<Product> findByNameContaining(String name);

    Optional<Product> findBySkuId(Long skuId);
}