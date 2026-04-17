package com.calendartodo.infrastructure.persistence.converter;

import com.calendartodo.domain.entity.Note;
import com.calendartodo.infrastructure.persistence.entity.NoteEntity;

/**
 * Note 实体转换器
 * 负责 Domain Entity 和 Infrastructure Entity 之间的转换
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class NoteConverter {

    private NoteConverter() {
    }

    /**
     * 将 NoteEntity 转换为 Domain Note
     *
     * @param entity 数据库实体
     * @return 领域实体
     */
    public static Note toDomain(NoteEntity entity) {
        if (entity == null) {
            return null;
        }

        return Note.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .content(entity.getContent())
                .date(entity.getDate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * 将 Domain Note 转换为 NoteEntity
     *
     * @param domain 领域实体
     * @return 数据库实体
     */
    public static NoteEntity toEntity(Note domain) {
        if (domain == null) {
            return null;
        }

        return NoteEntity.builder()
                .id(domain.getId())
                .userId(domain.getUserId())
                .content(domain.getContent())
                .date(domain.getDate())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}