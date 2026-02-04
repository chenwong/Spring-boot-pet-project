package com.example.demo.dto;

import lombok.Data;

import java.time.LocalDateTime;

// 领养申请响应
@Data
public class AdoptionApplicationVO {
    private Long id;
    private Long petId;
    private String petName;
    private String petPhoto;
    private String applicantName;
    private String applicantPhone;
    private Integer status;
    private String statusText;
    private String reason;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
}
