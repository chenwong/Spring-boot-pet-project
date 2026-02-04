package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// 提交领养申请请求
@Data
public class AdoptionApplyRequest {
    @NotNull(message = "宠物ID不能为空")
    private Long petId;

    @NotBlank(message = "真实姓名不能为空")
    @Size(max = 50, message = "姓名过长")
    private String realName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    private String phone;

    @Pattern(regexp = "^\\d{17}[\\dX]$", message = "身份证号格式错误")
    private String idCard;

    @Email(message = "邮箱格式错误")
    private String email;

    @NotBlank(message = "居住地址不能为空")
    private String address;

    @NotNull(message = "请选择住房类型")
    private Integer housingType;

    @NotNull(message = "请选择是否有养宠经验")
    private Integer hasPetExperience;

    private String currentPets;

    @NotNull(message = "请确认家人是否同意")
    private Integer familyAgreement;

    @NotBlank(message = "请填写领养理由")
    private String reason;
}
