package com.example.demo.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class VerifyCodeService {

    private final Map<String, String> codeStore = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public String generateAndSendCode(String phone) {
        String code = String.format("%06d", new Random().nextInt(999999));
        codeStore.put(phone, code);

        // 5分钟后自动删除
        scheduler.schedule(() -> codeStore.remove(phone), 5, TimeUnit.MINUTES);

        System.out.println("验证码：" + code);
        return code;
    }

    public boolean verifyCode(String phone, String code) {
        String storedCode = codeStore.get(phone);
        if (storedCode != null && storedCode.equals(code)) {
            codeStore.remove(phone);
            return true;
        }
        return false;
    }
}
