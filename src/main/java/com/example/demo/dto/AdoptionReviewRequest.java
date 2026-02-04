package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

// 审核请求
@Data
public class AdoptionReviewRequest {
    @NotNull(message = "申请ID不能为空")
    private Long applicationId;

    @NotNull(message = "审核结果不能为空")
    private Integer status;  // 1-通过 2-拒绝

    private String remark;
}