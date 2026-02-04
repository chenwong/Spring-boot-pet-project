package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "adoption_application")
public class AdoptionApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 方式1：使用 @ManyToOne 关联
    @ManyToOne
    @JoinColumn(name = "pet_id", insertable = false, updatable = false)
    private Pet pet;

    @Column(name = "pet_id", nullable = false)
    private Long petId;

    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @Column(nullable = false)
    private Integer status = 0;  // 0-待审核 1-通过 2-拒绝 3-取消

    // 申请信息
    @Column(name = "real_name", nullable = false, length = 50)
    private String realName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "id_card", length = 18)
    private String idCard;

    @Column(length = 100)
    private String email;

    @Column(length = 200)
    private String address;

    @Column(name = "housing_type")
    private Integer housingType;

    @Column(name = "has_pet_experience")
    private Integer hasPetExperience;

    @Column(name = "current_pets", columnDefinition = "TEXT")
    private String currentPets;

    @Column(name = "family_agreement")
    private Integer familyAgreement;

    @Column(columnDefinition = "TEXT")
    private String reason;

    // 审核信息
    @Column(columnDefinition = "TEXT")
    private String remark;

//    @Column(name = "handler_id")
//    private Long handlerId;
//
//    @Column(name = "handle_time")
//    private LocalDateTime handleTime;

    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Column(nullable = false)
    private Integer deleted = 0;

    @Transient
    private User applicant;
}