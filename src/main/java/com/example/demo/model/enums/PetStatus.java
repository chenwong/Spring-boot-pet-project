package com.example.demo.model.enums;

public enum PetStatus {
    AVAILABLE(1, "待领养"),
    REVIEWING(2, "审核中"),
    ADOPTED(3, "已领养"),
    UNAVAILABLE(4, "暂不上架"),
    BLACKLIST(5, "黑名单");

    private final int code;
    private final String description;

    PetStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }
    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return description;
    }
}
