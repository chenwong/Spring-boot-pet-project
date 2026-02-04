package com.example.demo.repository;

import com.example.demo.model.AdoptionApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdoptionApplicationRepository extends
        JpaRepository<AdoptionApplication, Long>,
        JpaSpecificationExecutor<AdoptionApplication> {

    // ==================== 基础查询（JPA 派生方法） ====================

    /**
     * 根据申请人查询申请列表
     */
    List<AdoptionApplication> findByApplicantIdOrderByCreateTimeDesc(Long applicantId);

    /**
     * 分页查询用户的申请
     */
    Page<AdoptionApplication> findByApplicantId(Long applicantId, Pageable pageable);

    /**
     * 根据状态查询
     */
    List<AdoptionApplication> findByStatus(Integer status);

    /**
     * 分页查询待审核申请
     */
    Page<AdoptionApplication> findByStatusOrderByCreateTimeAsc(Integer status, Pageable pageable);

    /**
     * 根据宠物ID和状态查询
     */
    List<AdoptionApplication> findByPetIdAndStatus(Long petId, Integer status);

    // ==================== 存在性检查 ====================

    /**
     * 检查用户是否已申请该宠物（自定义 JPQL）
     */
    @Query("""
        SELECT COUNT(a) > 0 FROM AdoptionApplication a 
        WHERE a.petId = :petId 
        AND a.applicantId = :userId 
        AND a.status IN (0, 1) 
    """)
    boolean existsByPetAndUser(
            @Param("petId") Long petId,
            @Param("userId") Long userId
    );

    /**
     * 统计宠物的待处理申请数
     */
    @Query("""
        SELECT COUNT(a) FROM AdoptionApplication a 
        WHERE a.petId = :petId AND a.status = 0 AND a.deleted = 0
    """)
    long countPendingByPetId(@Param("petId") Long petId);

    // ==================== 联表查询（Fetch Join） ====================

    /**
     * 查询申请详情（带宠物信息）
     */
    @Query("""
        SELECT a FROM AdoptionApplication a 
        LEFT JOIN FETCH Pet p ON a.petId = p.petId 
        WHERE a.id = :id
    """)
    Optional<AdoptionApplication> findByIdWithPet(@Param("id") Long id);

    /**
     * 查询用户的申请列表（带宠物信息）
     */
    @Query("""
        SELECT a FROM AdoptionApplication a 
        LEFT JOIN FETCH Pet p ON a.petId = p.petId 
        WHERE a.applicantId = :userId AND a.deleted = 0 
        ORDER BY a.createTime DESC
    """)
    List<AdoptionApplication> findByApplicantIdWithPet(@Param("userId") Long userId);

    // ==================== 批量更新 ====================

    /**
     * 拒绝宠物的其他申请（原生 SQL）
     */
    @Modifying
    @Query(value = """
        UPDATE adoption_application 
        SET status = 2, 
            remark = '该宠物已被领养', 
            handle_time = :now,
            handler_id = :handlerId 
        WHERE pet_id = :petId 
        AND status = 0 
        AND id != :approvedId
    """, nativeQuery = true)
    int rejectOtherApplications(
            @Param("petId") Long petId,
            @Param("approvedId") Long approvedId,
            @Param("handlerId") Long handlerId,
            @Param("now") LocalDateTime now
    );

    /**
     * 取消用户的待审核申请
     */
    @Modifying
    @Query("""
        UPDATE AdoptionApplication a 
        SET a.status = 3, a.updateTime = CURRENT_TIMESTAMP 
        WHERE a.id = :id AND a.applicantId = :userId AND a.status = 0
    """)
    int cancelApplication(
            @Param("id") Long id,
            @Param("userId") Long userId
    );

    // ==================== 统计查询 ====================

    /**
     * 统计各状态申请数量
     */
    @Query("""
        SELECT a.status, COUNT(a) FROM AdoptionApplication a 
        WHERE a.deleted = 0 GROUP BY a.status
    """)
    List<Object[]> countByStatus();

    /**
     * 查询今日申请数
     */
    @Query("""
        SELECT COUNT(a) FROM AdoptionApplication a 
        WHERE a.createTime >= :today AND a.deleted = 0
    """)
    long countTodayApplications(@Param("today") LocalDateTime today);
}
