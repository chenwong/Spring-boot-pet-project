package com.example.demo.controller;

import cn.hutool.db.PageResult;
import com.example.demo.dto.AdoptionApplicationVO;
import com.example.demo.dto.AdoptionApplyRequest;
import com.example.demo.dto.AdoptionReviewRequest;
import com.example.demo.dto.Result;
import com.example.demo.service.AdoptionService;
// ✅ Spring Boot 3.x（推荐）
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/adoption")
public class AdoptionController {

    @Autowired
    private AdoptionService adoptionService;

    /**
     * 提交领养申请
     */
    @PostMapping("/apply")
    public Result<Long> apply(@Valid @RequestBody AdoptionApplyRequest request,HttpSession session) {
        if (session == null) {
            throw new RuntimeException("未登录");
        }
        Long userId = (Long) session.getAttribute("user_id");
        Long applicationId = adoptionService.apply(request, userId);
        return Result.success(applicationId);
    }

//    /**
//     * 我的申请列表
//     */
//    @GetMapping("/my-applications")
//    public Result<PageResult<AdoptionApplicationVO>> listMyApplications(
//            @RequestParam(defaultValue = "1") int page,
//            @RequestParam(defaultValue = "10") int size,HttpSession session) {
//        Long userId = (Long) session.getAttribute("user_id");
//        return Result.success(adoptionService.listMyApplications(userId, page, size));
//    }
//
//    /**
//     * 取消申请
//     */
//    @PostMapping("/cancel/{id}")
//    public Result<Void> cancel(@PathVariable Long id,HttpSession session) {
//        Long userId = (Long) session.getAttribute("user_id");
//        adoptionService.cancel(id, userId);
//        return Result.success();
//    }
//
//    /**
//     * 审核申请（管理员）
//     */
//    @PostMapping("/review")
//    @PreAuthorize("hasRole('ADMIN')")
//    public Result<Void> review(@Valid @RequestBody AdoptionReviewRequest request,HttpSession session) {
//        Long handlerId = (Long) session.getAttribute("user_id");
//        adoptionService.review(request, handlerId);
//        return Result.success();
//    }
//
//    /**
//     * 待审核列表（管理员）
//     */
//    @GetMapping("/pending")
//    @PreAuthorize("hasRole('ADMIN')")
//    public Result<PageResult<AdoptionApplicationVO>> listPending(
//            @RequestParam(defaultValue = "1") int page,
//            @RequestParam(defaultValue = "10") int size,HttpSession session) {
//        return Result.success(adoptionService.listPendingApplications(page, size));
//    }
}
