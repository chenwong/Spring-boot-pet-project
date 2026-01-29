package com.example.demo.controller;

import com.example.demo.model.dto.RegisterRequest;
import com.example.demo.model.dto.RegisterResponse;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class registerController {

    @Autowired
    private UserService userService;

    /**
     * 注册接口 - 支持文件上传
     * 注意：不能用 @RequestBody，要用 @RequestParam 接收表单数据
     */
    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<RegisterResponse> register(
            @RequestParam("username") String username,
            @RequestParam("email") String email,
            @RequestParam("password") String password) {

        // 构建请求对象
        RegisterRequest request = new RegisterRequest();
        request.setUsername(username);
        request.setEmail(email);
        request.setPassword(password);


        // 调用服务层
        RegisterResponse response = userService.register(request);

        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}
