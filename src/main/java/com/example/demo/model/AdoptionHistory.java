package com.example.demo.model;

import com.example.demo.dto.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Entity
@Table(name = "adoption_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdoptionHistory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", referencedColumnName = "id")
    private AdoptionApplication application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User adopter;

    @Column(name = "adoption_date", nullable = false)
    private LocalDate adoptionDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Column(name = "return_reason", columnDefinition = "TEXT")
    private String returnReason;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "visit_records", columnDefinition = "json")
    private String visitRecords; // 回访记录JSON

    @Column(name = "status")
    private Integer status = 1; // 1正常 2失联 3退还 4死亡

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
