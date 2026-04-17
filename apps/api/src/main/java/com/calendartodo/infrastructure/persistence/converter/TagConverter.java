package com.calendartodo.infrastructure.persistence.converter;

import com.calendartodo.domain.entity.Tag;
import com.calendartodo.infrastructure.persistence.entity.TagEntity;

/**
 * Tag 实体转换器
 * 负责 Domain Entity 和 Infrastructure Entity 之间的转换
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class TagConverter {

    private TagConverter() {
    }

    /**
     * 将 TagEntity 转换为 Domain Tag
     *
     * @param entity 数据库实体
     * @return 领域实体
     */
    public static Tag toDomain(TagEntity entity) {
        if (entity == null) {
            return null;
        }

        return Tag.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .name(entity.getName())
                .color(entity.getColor())
                .createdAt(entity.getCreatedAt())
                .deletedAt(entity.getDeletedAt())
                .build();
    }

    /**
     * 将 Domain Tag 转换为 TagEntity
     *
     * @param domain 领域实体
     * @return 数据库实体
     */
    public static TagEntity toEntity(Tag domain) {
        if (domain == null) {
            return null;
        }

        return TagEntity.builder()
                .id(domain.getId())
                .userId(domain.getUserId())
                .name(domain.getName())
                .color(domain.getColor())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getCreatedAt())
                .deletedAt(domain.getDeletedAt())
                .build();
    }
}