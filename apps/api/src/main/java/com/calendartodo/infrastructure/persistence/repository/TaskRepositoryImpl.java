package com.calendartodo.infrastructure.persistence.repository;

import com.calendartodo.domain.entity.Task;
import com.calendartodo.domain.repository.TaskRepository;
import com.calendartodo.infrastructure.persistence.TaskMapper;
import com.calendartodo.infrastructure.persistence.TaskTagMapper;
import com.calendartodo.infrastructure.persistence.converter.TaskConverter;
import com.calendartodo.infrastructure.persistence.entity.TaskEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Task 仓储实现类
 * 实现 Domain 层定义的 TaskRepository 接口
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Repository
@RequiredArgsConstructor
public class TaskRepositoryImpl implements TaskRepository {

    private final TaskMapper taskMapper;
    private final TaskTagMapper taskTagMapper;

    @Override
    public Optional<Task> findById(UUID id) {
        TaskEntity entity = taskMapper.selectById(id);
        return Optional.ofNullable(TaskConverter.toDomain(entity));
    }

    @Override
    public List<Task> findByUserIdAndDeletedAtIsNull(UUID userId) {
        List<TaskEntity> entities = taskMapper.findByUserIdAndDeletedAtIsNull(userId);
        return entities.stream()
                .map(TaskConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByUserIdAndDeletedAtIsNotNull(UUID userId) {
        List<TaskEntity> entities = taskMapper.findByUserIdAndDeletedAtIsNotNull(userId);
        return entities.stream()
                .map(TaskConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByUserIdAndIsCompletedAndDeletedAtIsNull(UUID userId, Boolean isCompleted) {
        List<TaskEntity> entities = taskMapper.findByUserIdAndIsCompletedAndDeletedAtIsNull(userId, isCompleted);
        return entities.stream()
                .map(TaskConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByUserIdAndDateBetweenAndDeletedAtIsNull(UUID userId, LocalDate startDate, LocalDate endDate) {
        List<TaskEntity> entities = taskMapper.findByUserIdAndDateBetweenAndDeletedAtIsNull(userId, startDate, endDate);
        return entities.stream()
                .map(TaskConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByUserIdAndDateAndDeletedAtIsNull(UUID userId, LocalDate date) {
        List<TaskEntity> entities = taskMapper.findByUserIdAndDateAndDeletedAtIsNull(userId, date);
        return entities.stream()
                .map(TaskConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> searchByKeyword(UUID userId, String keyword) {
        List<TaskEntity> entities = taskMapper.searchByKeyword(userId, keyword);
        return entities.stream()
                .map(TaskConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Task save(Task task) {
        TaskEntity entity = TaskConverter.toEntity(task);
        taskMapper.insert(entity);

        // 保存任务-标签关联
        if (task.getTags() != null && !task.getTags().isEmpty()) {
            List<UUID> tagIds = task.getTags().stream()
                    .map(tag -> tag.getId())
                    .collect(Collectors.toList());
            taskTagMapper.insertBatch(task.getId(), tagIds);
        }

        return task;
    }

    @Override
    public Task update(Task task) {
        TaskEntity entity = TaskConverter.toEntity(task);
        taskMapper.updateById(entity);

        // 更新任务-标签关联
        taskTagMapper.deleteByTaskId(task.getId());
        if (task.getTags() != null && !task.getTags().isEmpty()) {
            List<UUID> tagIds = task.getTags().stream()
                    .map(tag -> tag.getId())
                    .collect(Collectors.toList());
            taskTagMapper.insertBatch(task.getId(), tagIds);
        }

        return task;
    }

    @Override
    public void deleteById(UUID id) {
        taskMapper.deleteById(id);
    }
}