package com.example.demo.model.enums;

public enum Gender {
    UNKNOWN(0, "未知"),
    MALE(1, "公"),
    FEMALE(2, "母");

    private final int code;
    private final String description;

    Gender(int code, String description) {
        this.code = code;
        this.description = description;
    }
}
