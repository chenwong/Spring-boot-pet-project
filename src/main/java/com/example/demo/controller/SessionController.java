package com.example.demo.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class SessionController {

    @GetMapping("/current-user")
    public Map<String,Object> currentUser(HttpSession session){
        Long userId = (Long) session.getAttribute("userId");
        if(userId==null){
            return Map.of("userId", null);   // 未登录
        }
        return Map.of("userId", userId);
    }
}
