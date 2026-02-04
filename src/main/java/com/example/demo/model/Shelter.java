package com.example.demo.model;

import com.example.demo.dto.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shelters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shelter extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shelter_id")
    private Long shelterId;

    @Column(name = "shelter_name", nullable = false, length = 100)
    private String shelterName;

    @Column(name = "shelter_type", nullable = false)
    private Integer shelterType; // 1正规救助站 2个人救助 3医院 4志愿者组织

    @Column(name = "license_number", length = 100)
    private String licenseNumber;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "contact_phone", nullable = false, length = 20)
    private String contactPhone;

    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    @Column(name = "responsible_person", nullable = false, length = 50)
    private String responsiblePerson;

    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;

    @Column(name = "verification_status")
    private Integer verificationStatus = 0; // 0未认证 1审核中 2已认证 3认证失败

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "location_coords", columnDefinition = "json")
    private String locationCoords; // 经纬度坐标 {"lat": 39.9, "lng": 116.4}

    @OneToMany(mappedBy = "shelter", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Pet> pets = new ArrayList<>();
}