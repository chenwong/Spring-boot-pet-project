package com.example.demo.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Session 工具类
 */
public class SessionUtil {

    private static final String USER_ID_KEY = "userId";

    /**
     * 获取当前请求
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            throw new RuntimeException("非 Web 环境，无法获取 Request");
        }

        return attributes.getRequest();
    }

    /**
     * 获取 Session
     */
    public static HttpSession getSession() {
        return getRequest().getSession();
    }

    /**
     * 获取当前登录用户ID
     */
    public static Long getCurrentUserId() {
        HttpSession session = getSession();
        Long userId = (Long) session.getAttribute("user_id");

        if (userId == null) {
            throw new RuntimeException("未登录");
        }

        return userId;
    }

    /**
     * 安全获取用户ID（可能返回null）
     */
    public static Long getCurrentUserIdSafely() {
        try {
            return getCurrentUserId();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 设置用户ID到 Session
     */
    public static void setCurrentUserId(Long userId) {
        getSession().setAttribute(USER_ID_KEY, userId);
    }

    /**
     * 判断是否登录
     */
    public static boolean isLoggedIn() {
        return getCurrentUserIdSafely() != null;
    }

    /**
     * 清除 Session
     */
    public static void invalidate() {
        HttpSession session = getSession();
        session.invalidate();
    }
}
