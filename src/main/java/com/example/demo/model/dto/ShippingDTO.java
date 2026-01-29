package com.example.demo.model.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物流信息DTO
 */
@Data
@Builder
public class ShippingDTO {
    private String shippingId;
    private String trackingNo;
    private String carrier;
    private String carrierName;
    private String status;
    private LocalDateTime shippedTime;
    private LocalDateTime estimatedArrival;
    private List<ShippingTrackDTO> tracks;
}
