package com.example.demo.repository;

import com.example.demo.model.DataScope;
import com.example.demo.model.UserRole;
import com.example.demo.model.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 用户角色仓库接口
 */
@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    /**
     * 根据用户ID查询角色
     */
    Optional<UserRole> findByUserId(Long userId);

    /**
     * 批量查询角色（用于列表页权限校验）
     */
    Map<Long, UserRole> findByUserIdIn(List<Long> userIds);

    /**
     * 根据角色类型查询用户ID列表
     */
    List<Long> findUserIdsByType(RoleType roleType);

    /**
     * 检查用户是否拥有指定权限
     */
    boolean existsByPermissionsContaining(Long userId, String permissionCode);

    /**
     * 获取用户数据权限范围
     */
    DataScope existsByDataScope(Long userId);
}
