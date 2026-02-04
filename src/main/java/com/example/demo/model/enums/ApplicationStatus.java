package com.example.demo.model.enums;

public enum ApplicationStatus {
    PENDING(1, "待审核"),
    INITIAL_APPROVED(2, "初审通过"),
    HOME_VISIT(3, "家访中"),
    APPROVED(4, "审核通过"),
    ADOPTED(5, "已领养"),
    REJECTED(6, "已拒绝"),
    CANCELLED(7, "已取消");

    private final int code;
    private final String description;

    ApplicationStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }
}
