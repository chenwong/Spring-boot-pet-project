package com.example.demo.repository;

import com.example.demo.model.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PetRepository extends
        JpaRepository<Pet, Long>,
        JpaSpecificationExecutor<Pet> {

    // ==================== 基础查询（派生方法） ====================

    /**
     * 根据状态查询
     */
    List<Pet> findByStatus(Integer status);

    /**
     * 分页查询可领养宠物
     */
//    Page<Pet> findByStatusAndDeleted(Integer status, Integer deleted, Pageable pageable);

    /**
     * 根据送养人查询
     */
//    List<Pet> findByOwnerIdOrderByCreateTimeDesc(Long ownerId);

//    /**
//     * 根据送养人分页查询
//     */
//    Page<Pet> findByOwnerId(Long ownerId, Pageable pageable);

//    /**
//     * 根据类型查询
//     */
//    List<Pet> findByTypeAndStatus(String type, Integer status);

//    /**
//     * 根据类型分页查询
//     */
//    Page<Pet> findByTypeAndStatusAndDeleted(String type, Integer status, Integer deleted, Pageable pageable);

    // ==================== 模糊查询 ====================

    /**
     * 根据昵称模糊查询
     */
//    List<Pet> findByNameContainingAndStatus(String petName, Integer status);

    /**
     * 根据品种模糊查询
     */
    List<Pet> findByBreedContainingAndStatus(String breed, Integer status);

    /**
     * 综合搜索（昵称或品种）
     */
    @Query("""
        SELECT p FROM Pet p 
        WHERE p.status = :status 
        AND (p.petName LIKE %:keyword% OR p.breed LIKE %:keyword%)
    """)
    List<Pet> searchByKeyword(
            @Param("keyword") String keyword,
            @Param("status") Integer status
    );

    // ==================== 统计查询 ====================

    /**
     * 统计各状态宠物数量
     */
    @Query("""
        SELECT p.status, COUNT(p) FROM Pet p 
        GROUP BY p.status
    """)
    List<Object[]> countByStatus();

    /**
     * 统计某类型宠物数量
     */
//    long countByTypeAndStatusAndDeleted(String type, Integer status, Integer deleted);

    /**
     * 统计送养人的宠物数量
     */
//    long countByOwnerIdAndDeleted(Long ownerId, Integer deleted);

    // ==================== 存在性检查 ====================

    /**
     * 检查宠物是否属于某用户
     */
//    boolean existsByIdAndOwnerId(Long id, Long ownerId);

    /**
     * 检查昵称是否已存在（同用户下）
     */
//    boolean existsByNameAndOwnerIdAndDeleted(String name, Long ownerId, Integer deleted);

    // ==================== 更新操作 ====================

    /**
     * 更新宠物状态
     */
    @Modifying
    @Query("""
        UPDATE Pet p SET p.status = :status, p.updateTime = CURRENT_TIMESTAMP 
        WHERE p.petId = :id
    """)
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 批量更新状态
     */
    @Modifying
    @Query("""
        UPDATE Pet p SET p.status = :newStatus 
        WHERE p.petId IN :ids AND p.status = :oldStatus
    """)
    int batchUpdateStatus(
            @Param("ids") List<Long> ids,
            @Param("oldStatus") Integer oldStatus,
            @Param("newStatus") Integer newStatus
    );

//    /**
//     * 逻辑删除
//     */
//    @Modifying
//    @Query("""
//        UPDATE Pet p SET p.deleted = 1, p.updateTime = CURRENT_TIMESTAMP
//        WHERE p.petId = :id AND p.ownerId = :ownerId
//    """)
//    int logicDelete(@Param("id") Long id, @Param("ownerId") Long ownerId);

    // ==================== 联表查询（原生 SQL） ====================

//    /**
//     * 查询宠物详情（带主人信息）
//     */
//    @Query(value = """
//        SELECT p.*, u.username as owner_name, u.phone as owner_phone
//        FROM pet p
//        LEFT JOIN sys_user u ON p.owner_id = u.id
//        WHERE p.id = :id AND p.deleted = 0
//    """, nativeQuery = true)
//    Optional<Pet> findByIdWithOwner(@Param("id") Long id);

//    /**
//     * 查询推荐宠物（按创建时间倒序）
//     */
//    @Query(value = """
//        SELECT * FROM pet
//        WHERE status = 0 AND deleted = 0
//        ORDER BY create_time DESC
//        LIMIT :limit
//    """, nativeQuery = true)
//    List<Pet> findRecommendPets(@Param("limit") int limit);

    // ==================== 复杂条件查询 ====================

//    /**
//     * 多条件筛选宠物
//     */
//    @Query("""
//        SELECT p FROM Pet p
//        WHERE p.deleted = 0
//        AND (:status IS NULL OR p.status = :status)
//        AND (:type IS NULL OR p.type = :type)
//        AND (:gender IS NULL OR p.gender = :gender)
//        AND (:minAge IS NULL OR p.age >= :minAge)
//        AND (:maxAge IS NULL OR p.age <= :maxAge)
//        AND (:breed IS NULL OR p.breed LIKE %:breed%)
//    """)
//    Page<Pet> findByConditions(
//            @Param("status") Integer status,
//            @Param("type") String type,
//            @Param("gender") Integer gender,
//            @Param("minAge") Integer minAge,
//            @Param("maxAge") Integer maxAge,
//            @Param("breed") String breed,
//            Pageable pageable
//    );
}
