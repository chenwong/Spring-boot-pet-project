package com.example.demo.model;

import com.example.demo.dto.BaseEntity;
import com.example.demo.model.enums.Gender;
import com.example.demo.model.enums.PetStatus;
import com.example.demo.model.enums.PetType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pets", indexes = {
        @Index(name = "idx_pets_status", columnList = "status,city"),
        @Index(name = "idx_pets_type", columnList = "pet_type,status"),
        @Index(name = "idx_pets_urgent", columnList = "is_urgent,status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pet extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pet_id")
    private Long petId;

    @Column(name = "pet_name", nullable = false, length = 50)
    private String petName;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "pet_type", nullable = false)
    private PetType petType;

    @Column(name = "breed", nullable = false, length = 100)
    private String breed;

    @Column(name = "secondary_breed", length = 100)
    private String secondaryBreed;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "gender", nullable = false)
    private Gender gender;

    @Column(name = "age_months")
    private Integer ageMonths;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "weight_kg", precision = 4, scale = 1)
    private BigDecimal weightKg;

    @Column(name = "size")
    private Integer size; // 1小型 2中型 3大型

    @Column(name = "coat_color", length = 100)
    private String coatColor;

    @Column(name = "coat_length")
    private Integer coatLength; // 1短毛 2中长毛 3长毛

    @Column(name = "special_marks", columnDefinition = "TEXT")
    private String specialMarks;

    @Column(name = "sterilized")
    private Integer sterilized; // 0未绝育 1已绝育 2未到时

    @Column(name = "vaccinated")
    private Integer vaccinated; // 0未接种 1部分 2齐全

//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(name = "vaccine_details", columnDefinition = "json")
//    private String vaccineDetails; // JSON存储疫苗详情

    @Column(name = "dewormed")
    private Integer dewormed;

//    @Column(name = "health_status")
//    private Integer healthStatus; // 1健康 2慢性病 3康复中 4特殊照顾
//
//    @Column(name = "health_description", columnDefinition = "TEXT")
//    private String healthDescription;

//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(name = "temperament_tags", columnDefinition = "json")
//    private List<String> temperamentTags = new ArrayList<>();

//    @Column(name = "energy_level")
//    private Integer energyLevel; // 1低 2中 3高
//
//    @Column(name = "good_with_kids")
//    private Integer goodWithKids; // 0否 1是 2未知
//
//    @Column(name = "good_with_dogs")
//    private Integer goodWithDogs;
//
//    @Column(name = "good_with_cats")
//    private Integer goodWithCats;

    @Column(name = "training_level")
    private Integer trainingLevel; // 0未训练 1基础 2良好

    @Column(name = "source_type", nullable = false)
    private Integer sourceType; // 1救助站 2个人救助 3流浪狗 4转移

    @Column(name = "rescue_date")
    private LocalDate rescueDate;

    @Column(name = "rescue_story", columnDefinition = "TEXT")
    private String rescueStory;

    @Column(name = "original_location", length = 255)
    private String originalLocation;

    @Column(name = "primary_photo", nullable = false, length = 255)
    private String primaryPhoto;

//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(name = "photo_album", columnDefinition = "json")
//    private List<String> photoAlbum = new ArrayList<>();

    @Column(name = "video_url", length = 255)
    private String videoUrl;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "status", nullable = false)
    private PetStatus status = PetStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shelter_id")
    private Shelter shelter;

    @Column(name = "location_city", nullable = false, length = 50)
    private String locationCity;

    @Column(name = "location_district", length = 50)
    private String locationDistrict;

    @Column(name = "is_urgent")
    private Boolean isUrgent = false;

    @Column(name = "urgency_deadline")
    private LocalDate urgencyDeadline;

    @Column(name = "adoption_fee", precision = 10, scale = 2)
    private BigDecimal adoptionFee = BigDecimal.ZERO;

    @Column(name = "requirements", columnDefinition = "TEXT")
    private String requirements;

    @Column(name = "unavailable_reason", columnDefinition = "TEXT")
    private String unavailableReason;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "favorite_count")
    private Integer favoriteCount = 0;

    // 方式1：指定正确的列名
    @Column(name = "created_at")  // 数据库实际字段名
    private LocalDateTime createTime;

    @Column(name = "updated_at")
    private LocalDateTime updateTime;

    // 关联关系
    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MedicalRecord> medicalRecords = new ArrayList<>();

    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<com.example.demo.model.AdoptionApplication> applications = new ArrayList<>();

    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AdoptionHistory> adoptionHistories = new ArrayList<>();
}