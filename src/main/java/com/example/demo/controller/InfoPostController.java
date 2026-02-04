package com.example.demo.controller;

import com.example.demo.dto.InfoPostRequest;
import com.example.demo.dto.InfoPostVO;
import com.example.demo.dto.PageResult;
import com.example.demo.dto.Result;
import com.example.demo.service.InfoPostService;
import com.example.demo.util.SessionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class InfoPostController {

    @Autowired
    private InfoPostService infoPostService;

    /**
     * 发布动态
     */
    @PostMapping("/infopost")
    public Result<Long> publish(@Validated @RequestBody InfoPostRequest request) {
        Long userId = SessionUtil.getCurrentUserId();
        Long postId = infoPostService.publish(request, userId);
        return Result.success(postId);
    }

    /**
     * 获取动态列表
     */
//    @GetMapping("/infopost")
//    public Result<PageResult<InfoPostVO>> getList(
//            @RequestParam(defaultValue = "1") int page,
//            @RequestParam(defaultValue = "10") int size) {
//        return Result.success(infoPostService.getList(page, size));
//    }

    /**
     * 获取我的动态
     */
//    @GetMapping("/infopost/my")
//    public Result<PageResult<InfoPostVO>> getMyPosts(
//            @RequestParam(defaultValue = "1") int page,
//            @RequestParam(defaultValue = "10") int size) {
//        Long userId = SessionUtil.getCurrentUserId();
//        return Result.success(infoPostService.getUserPosts(userId, page, size));
//    }

    /**
     * 删除动态
     */
//    @DeleteMapping("/infopost/{id}")
//    public Result<Void> delete(@PathVariable Long id) {
//        Long userId = SessionUtil.getCurrentUserId();
//        infoPostService.delete(id, userId);
//        return Result.success();
//    }
}
