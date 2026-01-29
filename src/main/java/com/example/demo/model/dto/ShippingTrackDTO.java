package com.example.demo.model.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流轨迹DTO
 */
@Data
@Builder
public class ShippingTrackDTO {
    private LocalDateTime time;
    private String status;
    private String description;
    private String location;
    private String operator;
}
