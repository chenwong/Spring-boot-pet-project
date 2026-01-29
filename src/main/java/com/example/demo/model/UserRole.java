package com.example.demo.model;

import com.example.demo.model.enums.RoleType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import javax.management.relation.RoleStatus;
import java.util.Collections;
import java.util.Set;

/**
 * 用户角色（领域实体）
 */
@Entity
@Table(name = "user_role")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "userId")
public class UserRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private final Long userId;

    private final RoleType type;
    private final Set<String> permissions;
    @JdbcTypeCode(SqlTypes.JSON)   // Hibernate 6+ 专用
    @Column(columnDefinition = "json")
    private final DataScope dataScope;
    private final String businessLine;
    private final Long merchantId;
    @JdbcTypeCode(SqlTypes.JSON)   // Hibernate 6+ 专用
    @Column(columnDefinition = "json")
    private final RoleStatus status;
    private final long version;

    public boolean existsByPermissionsContaining(String permissionCode) {
        return permissions.contains(permissionCode) ||
                permissions.contains("*"); // 超级权限
    }

    public boolean hasDataScope(Long targetId) {
        if (dataScope == null) return false;
        return dataScope.contains(targetId);
    }

//    public boolean isActive() {
//        return status == RoleStatus.ACTIVE;
//    }

    public static UserRole defaultRole(Long userId) {
        return UserRole.builder()
                .userId(userId)
                .type(RoleType.CUSTOMER)
                .permissions(Collections.emptySet())
                .dataScope(DataScope.empty())
//                .status(RoleStatus.ACTIVE)
                .version(0)
                .build();
    }
}
