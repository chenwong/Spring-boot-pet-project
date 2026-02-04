package com.example.demo.controller;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.model.User;
import com.example.demo.dto.Result;
import com.example.demo.dto.SimpleRegisterRequest;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;

    /**
     * 简化注册（仅用户名+密码）
     */
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody SimpleRegisterRequest request) {
        User user = userService.simpleRegister(request);
        return Result.success("注册成功", user);
    }

    /**
     * 检查用户名是否可用
     */
    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        // 注意：第一个是 message（String），第二个是 data（Boolean）
        return Result.success(exists ? "用户名已被使用" : "用户名可用", !exists);
    }


    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                       HttpSession session) {
        User user = userService.login(request.getUsername(), request.getPassword());

        // 存入Session
        session.setAttribute("user_id",user.getUser_id());
        session.setAttribute("username", user.getUsername());


        LoginResponse response = new LoginResponse();
        response.setUserId(user.getUser_id());
        response.setUsername(user.getUsername());

        return Result.success(response);
    }
}
