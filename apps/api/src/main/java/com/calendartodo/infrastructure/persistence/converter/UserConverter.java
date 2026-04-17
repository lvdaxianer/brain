package com.calendartodo.infrastructure.persistence.converter;

import com.calendartodo.domain.entity.User;
import com.calendartodo.infrastructure.persistence.entity.UserEntity;

import java.util.UUID;

/**
 * User 实体转换器
 * 负责 Domain Entity 和 Infrastructure Entity 之间的转换
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class UserConverter {

    private UserConverter() {
    }

    /**
     * 将 UserEntity 转换为 Domain User
     *
     * @param entity 数据库实体
     * @return 领域实体
     */
    public static User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        return User.builder()
                .id(UUID.fromString(entity.getId()))
                .email(entity.getEmail())
                .password(entity.getPassword())
                .avatar(entity.getAvatar())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * 将 Domain User 转换为 UserEntity
     *
     * @param domain 领域实体
     * @return 数据库实体
     */
    public static UserEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }

        return UserEntity.builder()
                .id(domain.getId().toString())
                .email(domain.getEmail())
                .password(domain.getPassword())
                .avatar(domain.getAvatar())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}