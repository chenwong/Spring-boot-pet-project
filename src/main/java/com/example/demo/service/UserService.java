package com.example.demo.service;

import com.example.demo.model.dto.*;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.JwtUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public RegisterResponse register(RegisterRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            return RegisterResponse.builder()
                    .success(false)
                    .message("用户名已被使用")
                    .build();
        }

        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            return RegisterResponse.builder()
                    .success(false)
                    .message("邮箱已被注册")
                    .build();
        }

        // 创建用户实体
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
//        user.setNickname(request.getNickname());
//        user.setPhone(request.getPhone());
//        user.setCreatedAt(LocalDateTime.now());
//        user.setEnabled(true);

//        // 处理头像上传
//        if (avatar != null && !avatar.isEmpty()) {
//            String avatarUrl = saveAvatar(avatar);
//            user.setAvatarUrl(avatarUrl);
//        }

        // 保存用户
        userRepository.save(user);

        return RegisterResponse.builder()
                .success(true)
                .message("注册成功")
                .userId(user.getId())
                .build();
    }

//    private String saveAvatar(MultipartFile file) {
//        try {
//            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
//            Path path = Paths.get("uploads/avatars/" + fileName);
//            Files.createDirectories(path.getParent());
//            Files.write(path, file.getBytes());
//            return "/uploads/avatars/" + fileName;
//        } catch (IOException e) {
//            throw new RuntimeException("头像保存失败", e);
//        }
//    }

        @Autowired
        private JwtUtil jwtUtil;

        @Transactional
        public LoginResponse login(LoginRequest request) {
            // 1. 查找用户
            User user = userRepository.findByUsername(request.getUsername())
                    .orElse(null);

            if (user == null) {
                return LoginResponse.builder()
                        .success(false)
                        .message("用户名或密码错误")
                        .build();
            }

//            // 2. 检查账户是否启用
//            if (!user.getEnabled()) {
//                return LoginResponse.builder()
//                        .success(false)
//                        .message("账户已被禁用")
//                        .build();
//            }

            System.out.println("tttt");
            System.out.println(user.getPassword());
            // 3. 验证密码
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                return LoginResponse.builder()
                        .success(false)
                        .message("用户名或密码错误")
                        .build();
            }

//            // 4. 更新最后登录时间
//            userRepository.updateLastLoginTime(user.getId(), LocalDateTime.now());

            // 5. 生成 JWT Token
            String token = jwtUtil.generateToken(user.getUsername());

            // 6. 构建用户信息
            UserDTO userDTO = UserDTO.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .build();

            // 7. 返回响应
            return LoginResponse.builder()
                    .success(true)
                    .message("登录成功")
                    .token(token)
                    .userDTO(userDTO)
                    .redirectUrl("index.html")
                    .build();
        }
    }

