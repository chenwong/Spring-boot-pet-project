package com.example.demo.model.enums;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // ==================== 系统级错误 (1xxxx) ====================
    SYSTEM_ERROR(10000, "系统繁忙，请稍后重试"),
    PARAM_ERROR(10001, "参数错误"),
    DATABASE_ERROR(10002, "数据库操作失败"),
    REDIS_ERROR(10003, "缓存服务异常"),
    FILE_UPLOAD_ERROR(10004, "文件上传失败"),

    // ==================== 用户模块 (2xxxx) ====================
    USER_NOT_FOUND(20001, "用户不存在"),
    USER_ALREADY_EXISTS(20002, "用户已存在"),
    USERNAME_ALREADY_USED(20003, "用户名已被使用"),  // <-- 新增
    PHONE_ALREADY_REGISTERED(20004, "手机号已注册"),
    EMAIL_ALREADY_REGISTERED(20005, "邮箱已被注册"),
    PASSWORD_ERROR(20006, "密码错误"),
    USER_DISABLED(20007, "账号已被禁用"),
    USER_NOT_LOGIN(20008, "用户未登录"),

    // ==================== 验证码模块 (3xxxx) ====================
    VERIFY_CODE_ERROR(30001, "验证码错误"),
    VERIFY_CODE_EXPIRED(30002, "验证码已过期"),
    VERIFY_CODE_SEND_FAILED(30003, "验证码发送失败"),
    VERIFY_CODE_TOO_FREQUENT(30004, "发送过于频繁，请稍后再试"),
    VERIFY_CODE_NOT_SEND(30005, "请先获取验证码"),

    // ==================== 认证授权 (4xxxx) ====================
    UNAUTHORIZED(40001, "未登录或Token已过期"),
    FORBIDDEN(40002, "无权访问"),
    TOKEN_INVALID(40003, "无效的Token"),
    TOKEN_EXPIRED(40004, "Token已过期"),

    // ==================== 业务逻辑 (5xxxx) ====================
    PET_NOT_FOUND(50001, "宠物信息不存在"),
    PET_ALREADY_ADOPTED(50002, "该宠物已被领养"),
    APPLICATION_NOT_FOUND(50003, "申请记录不存在"),
    APPLICATION_ALREADY_EXISTS(50004, "您已提交过申请"),
    FILE_TOO_LARGE(50005, "文件大小超出限制"),
    FILE_TYPE_NOT_SUPPORT(50006, "不支持的文件类型");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
