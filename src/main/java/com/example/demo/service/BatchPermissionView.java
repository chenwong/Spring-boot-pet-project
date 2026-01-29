package com.example.demo.service;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 批量权限视图（供接口返回）
 */
@Getter
@AllArgsConstructor
public class BatchPermissionView {
    private final int total;
    private final int allowed;
    private final int denied;
    private final int masked;
    private final int audit;
}
