package com.example.demo.model.enums;

public enum HousingType {
    APARTMENT(1, "公寓"),
    VILLA(2, "别墅"),
    RURAL(3, "农村自建房"),
    OTHER(4, "其他");

    private final int code;
    private final String description;

    HousingType(int code, String description) {
        this.code = code;
        this.description = description;
    }
}
