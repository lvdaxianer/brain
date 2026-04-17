package com.calendartodo.infrastructure.persistence.converter;

import com.calendartodo.domain.entity.Task;
import com.calendartodo.domain.entity.Tag;
import com.calendartodo.domain.factory.TaskFactory;
import com.calendartodo.infrastructure.persistence.entity.TaskEntity;
import com.calendartodo.infrastructure.persistence.entity.TagEntity;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Task 实体转换器
 * 负责 Domain Entity 和 Infrastructure Entity 之间的转换
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class TaskConverter {

    private TaskConverter() {
    }

    /**
     * 将 TaskEntity 转换为 Domain Task
     *
     * @param entity 数据库实体
     * @return 领域实体
     */
    public static Task toDomain(TaskEntity entity) {
        if (entity == null) {
            return null;
        }

        List<Tag> tags = entity.getTags() != null
                ? entity.getTags().stream()
                    .map(TagConverter::toDomain)
                    .collect(Collectors.toList())
                : Collections.emptyList();

        return TaskFactory.rebuildTask(
                entity.getId(),
                entity.getUserId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getDate(),
                entity.getTime(),
                parseCycleType(entity.getCycleType()),
                entity.getCycleValue(),
                entity.getRemindDays(),
                entity.getIsCompleted(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt(),
                tags
        );
    }

    /**
     * 将 Domain Task 转换为 TaskEntity
     *
     * @param domain 领域实体
     * @return 数据库实体
     */
    public static TaskEntity toEntity(Task domain) {
        if (domain == null) {
            return null;
        }

        List<TagEntity> tagEntities = domain.getTags() != null
                ? domain.getTags().stream()
                    .map(TagConverter::toEntity)
                    .collect(Collectors.toList())
                : Collections.emptyList();

        return TaskEntity.builder()
                .id(domain.getId())
                .userId(domain.getUserId())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .date(domain.getDate())
                .time(domain.getTime())
                .cycleType(domain.getCycleType() != null ? domain.getCycleType().name() : null)
                .cycleValue(domain.getCycleValue())
                .remindDays(domain.getRemindDays())
                .isCompleted(domain.getIsCompleted())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .deletedAt(domain.getDeletedAt())
                .tags(tagEntities)
                .build();
    }

    private static Task.CycleType parseCycleType(String cycleType) {
        if (cycleType == null) {
            return Task.CycleType.NONE;
        }
        try {
            return Task.CycleType.valueOf(cycleType);
        } catch (IllegalArgumentException e) {
            return Task.CycleType.NONE;
        }
    }
}