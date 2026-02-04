package com.example.demo.service;

import cn.hutool.db.PageResult;
import com.example.demo.dto.AdoptionApplicationVO;
import com.example.demo.dto.AdoptionApplyRequest;
import com.example.demo.dto.AdoptionReviewRequest;

public interface AdoptionService {
    // 提交申请
    Long apply(AdoptionApplyRequest request, Long userId);

    // 审核申请
    void review(AdoptionReviewRequest request, Long handlerId);

    // 取消申请
    void cancel(Long applicationId, Long userId);

//    // 查询我的申请
//    PageResult<AdoptionApplicationVO> listMyApplications(Long userId, int page, int size);

//    // 查询待审核列表（管理员）
//    PageResult<AdoptionApplicationVO> listPendingApplications(int page, int size);
}
