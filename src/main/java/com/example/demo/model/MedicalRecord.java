package com.example.demo.model;

import com.example.demo.dto.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "medical_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Long recordId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @Column(name = "record_type", nullable = false)
    private Integer recordType; // 1疫苗 2驱虫 3治病 4体检

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(name = "vaccine_name", length = 100)
    private String vaccineName; // 疫苗名称（如适用）

    @Column(name = "valid_until")
    private LocalDate validUntil; // 有效期至

    @Column(name = "veterinarian", length = 50)
    private String veterinarian;

    @Column(name = "clinic_name", length = 100)
    private String clinicName;

    @Column(name = "cost", precision = 10, scale = 2)
    private BigDecimal cost;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "photos", columnDefinition = "json")
    private String photos; // 医疗单据照片JSON数组

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
