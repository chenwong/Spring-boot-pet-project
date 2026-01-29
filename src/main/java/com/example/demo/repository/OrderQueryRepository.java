package com.example.demo.repository;

import com.example.demo.model.Order;
import com.example.demo.model.OrderId;
//import com.example.demo.model.OrderSpecification;
import com.example.demo.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository   // ✅ 告诉 Spring 这是 Bean
public interface OrderQueryRepository extends JpaRepository<Order, String> {
    Optional<Order> findById(OrderId id);

    Optional<Order> findByOrderNo(String orderNo);

    Page<Order> findByUserId(Long userId, Pageable pageable);

//    Page<Order> findAll(OrderSpecification spec, Pageable pageable);

    long countByUserId(Long userId);

//    long countByUserIdAndStatus(Long userId, OrderStatus status);

//    List<Order> findByStatusInAndCreatedAtBefore(
//            List<OrderStatus> statuses,
//            LocalDateTime before,
//            Pageable pageable
//    );
}
