package com.example.demo.model.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 地址DTO
 */
@Data
@Builder
public class AddressDTO {
    private String province;
    private String city;
    private String district;
    private String detail;
    private String contactName;
    private String phone;
    private String zipCode;
    private String fullAddress;
}
