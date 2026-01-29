package com.example.demo.repository;

import com.example.demo.model.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ==================== 基础查询方法 ====================

    /**
     * 根据用户名查找用户
     */
    @Transactional
    @Query("SELECT u FROM User u WHERE u.username = :username")
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);

    /**
     * 根据用户名或邮箱查找用户（用于登录）
     */
    @Query("SELECT u FROM User u WHERE u.username = :username")
    Optional<User> findByUsernameOrEmail(@Param("username") String username);

    // ==================== 存在性检查 ====================

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);

//    /**
//     * 检查手机号是否存在
//     */
//    boolean existsByPhone(String phone);
//
//    // ==================== 条件查询 ====================
//
//    /**
//     * 根据启用状态查询用户
//     */
//    List<User> findByEnabled(Boolean enabled);
//
//    /**
//     * 根据昵称模糊查询
//     */
//    List<User> findByNicknameContaining(String nickname);
//
//    /**
//     * 查询创建时间在指定时间之后的用户
//     */
//    List<User> findByCreatedAtAfter(LocalDateTime dateTime);
//
//    /**
//     * 查询最近注册的用户（按时间倒序）
//     */
//    List<User> findTop10ByOrderByCreatedAtDesc();

    // ==================== 自定义 JPQL 查询 ====================

    /**
     * 根据用户名模糊搜索
     */
    @Query("SELECT u FROM User u WHERE u.username LIKE %:keyword%")
    List<User> searchByUsername(@Param("keyword") String keyword);

//    /**
//     * 统计用户数量
//     */
//    @Query("SELECT COUNT(u) FROM users u WHERE u.enabled = true")
//    Long countActiveUsers();

//    /**
//     * 查询指定时间段内注册的用户
//     */
//    @Query("SELECT u FROM users u WHERE u.createdAt BETWEEN :start AND :end")
//    List<User> findByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ==================== 更新操作 ====================

//    /**
//     * 更新用户启用状态
//     */
//    @Modifying
//    @Query("UPDATE users u SET u.enabled = :enabled WHERE u.id = :id")
//    int updateEnabledStatus(@Param("id") Long id, @Param("enabled") Boolean enabled);
//
//    /**
//     * 更新用户头像
//     */
//    @Modifying
//    @Query("UPDATE users u SET u.avatarUrl = :avatarUrl WHERE u.id = :id")
//    int updateAvatar(@Param("id") Long id, @Param("avatarUrl") String avatarUrl);
//
//    /**
//     * 更新最后登录时间
//     */
//    @Modifying
//    @Query("UPDATE users u SET u.lastLoginAt = :loginTime WHERE u.id = :id")
//    int updateLastLoginTime(@Param("id") Long id, @Param("loginTime") LocalDateTime loginTime);

    // ==================== 删除操作 ====================

//    /**
//     * 根据用户名删除
//     */
//    void deleteByUsername(String username);
//
//    /**
//     * 删除未激活的过期账户（自定义清理任务用）
//     */
//    @Modifying
//    @Query("DELETE FROM users u WHERE u.enabled = false AND u.createdAt < :date")
//    int deleteInactiveUsersBefore(@Param("date") LocalDateTime date);
}
