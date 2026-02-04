package com.example.demo.dto;

import lombok.Data;

import java.util.List;

// 响应 VO
@Data
public class InfoPostVO {
    private Long id;
    private Long userId;
    private String username;
    private String userAvatar;
    private String content;
    private String topic;
    private List<String> images;
    private Integer likeCount;
    private Integer commentCount;
    private String createTime;
}