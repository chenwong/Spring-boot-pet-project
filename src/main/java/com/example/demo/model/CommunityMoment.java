package com.example.demo.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "communitymoment")
public class CommunityMoment {
    @jakarta.persistence.Id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(length = 500)
    private String content;

    private String topic;  // daily, adoption, help, knowledge, show

    @ElementCollection
    private List<String> images;

    private Integer likeCount = 0;

    private Integer commentCount = 0;

    @CreationTimestamp
    private LocalDateTime createTime;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}