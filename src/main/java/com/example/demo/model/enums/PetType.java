package com.example.demo.model.enums;

public enum PetType {
    DOG(1, "狗"),
    CAT(2, "猫"),
    OTHER(3, "其他");

    private final int code;
    private final String description;

    PetType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() { return code; }
    public String getDescription() { return description; }
}







