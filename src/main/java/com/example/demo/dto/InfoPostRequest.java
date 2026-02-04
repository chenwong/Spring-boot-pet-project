package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

// 请求 DTO
@Data
public class InfoPostRequest {
    @NotBlank(message = "内容不能为空")
    @Size(max = 500, message = "内容最多500字")
    private String content;

    private String topic;

    private List<String> images;
}
