package com.example.demo.model.dto;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付信息DTO
 */
@Data
@Builder
public class PaymentDTO {
    private String paymentId;
    private String paymentNo;
    private String paymentMethod;
    private String paymentStatus;
    private BigDecimal paidAmount;
    private LocalDateTime paidTime;
}
