package com.example.demo.service;

import com.example.demo.dto.InfoPostRequest;
import com.example.demo.dto.InfoPostVO;
import com.example.demo.dto.PageResult;

public interface InfoPostService {

    // 发布动态
    Long publish(InfoPostRequest request, Long userId);

    // 获取动态列表
//    PageResult<InfoPostVO> getList(int page, int size);

    // 获取用户动态
//    PageResult<InfoPostVO> getUserPosts(Long userId, int page, int size);

    // 删除动态
    void delete(Long postId, Long userId);
}