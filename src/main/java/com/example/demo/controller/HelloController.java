package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")  // 添加路径
    public String hello(@RequestParam(required = false) String name) {  // 修复参数
        return "Hello " + (name != null ? name : "Spring Boot") + "!";
    }
}