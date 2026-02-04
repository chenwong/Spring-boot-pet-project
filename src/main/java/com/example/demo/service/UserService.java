package com.example.demo.service;

import com.example.demo.exception.BusinessException;
import com.example.demo.model.User;
import com.example.demo.dto.SimpleRegisterRequest;
import com.example.demo.model.enums.ErrorCode;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public User simpleRegister(SimpleRegisterRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }

        // 创建用户
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        User savedUser = userRepository.save(user);
        savedUser.setPassword(null); // 脱敏

        return savedUser;
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }


        @Autowired
        private HttpSession session;

        public User login(String username, String password) {
            // 1. 参数校验
            if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
                throw new BusinessException("用户名或密码不能为空");
            }

            System.out.println("111");
            System.out.println(username);
            // 2. 查询用户
            User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("用户不存在"));

            if (user.getUsername().isEmpty()) {
                throw new BusinessException("用户不存在");
            }
//
//            // 3. 检查账户状态
//            checkUserStatus(user);

//            // 4. 检查是否被锁定（基于内存或Redis）
//            checkLoginLock(user.getId());

            // 5. 校验密码
            if ( !password.equals(user.getPassword())) {
//                handleLoginFail(user.getUser_id());

                throw new BusinessException("密码错误");
            }

            // 6. 登录成功处理
//            handleLoginSuccess(user);

            // 7. 存入Session
//            session.setAttribute("user_id", user);

            // 8. 脱敏处理（不返回密码）
//            user.get().setPassword(null);

            return user;
        }


}