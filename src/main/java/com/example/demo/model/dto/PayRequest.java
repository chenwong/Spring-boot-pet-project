package com.example.demo.model.dto;

import com.example.demo.model.Order;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayRequest {

    @NotNull
    private Order.PayMethod payMethod;

    private String transactionId;
}
