package com.example.demo.model.dto;

public class UserDTO {
    private Long id;
    private String username;
    private String email;

    // 私有构造
    private UserDTO(Builder builder) {
        this.id = builder.id;
        this.username = builder.username;
        this.email = builder.email;
    }

    // Getter 方法
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }

    // Builder 静态内部类
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String username;
        private String email;


        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }


        public UserDTO build() {
            return new UserDTO(this);
        }
    }
}