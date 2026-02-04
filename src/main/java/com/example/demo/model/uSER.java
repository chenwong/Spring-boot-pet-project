package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user") // 指定数据库表名为users（避免与SQL保留字冲突）
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long user_id; // 主键自增

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    private String phone;


    // Lombok自动生成getter/setter/equals/hashCode/toString
    // 如需手动实现可移除@Data注解并添加方法
}
