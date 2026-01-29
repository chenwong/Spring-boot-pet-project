package com.example.demo.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateOrderDTO {

    /** 订单金额（单位：分） */
    @NotNull(message = "订单金额不能为空")
    @Positive(message = "订单金额必须大于 0")
    private BigDecimal amount;
}
