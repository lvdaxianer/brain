package com.calendartodo.application.usecase;

import com.calendartodo.domain.entity.Task;
import com.calendartodo.domain.entity.Tag;
import com.calendartodo.domain.event.DomainEventPublisher;
import com.calendartodo.domain.event.TaskCreatedEvent;
import com.calendartodo.domain.event.TaskCompletedEvent;
import com.calendartodo.domain.event.TaskDeletedEvent;
import com.calendartodo.domain.factory.TaskFactory;
import com.calendartodo.domain.repository.TaskRepository;
import com.calendartodo.domain.repository.TagRepository;
import com.calendartodo.web.dto.CreateTaskRequest;
import com.calendartodo.web.dto.UpdateTaskRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Task 用例类
 * 负责处理 Task 相关的业务逻辑，依赖 Domain 层的 Repository 接口
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Component
@RequiredArgsConstructor
public class TaskUseCase {

    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;
    private final DomainEventPublisher eventPublisher;

    /**
     * 创建任务
     *
     * @param userId  用户ID
     * @param request 创建请求
     * @return 创建的任务
     */
    @Transactional
    public Task createTask(UUID userId, CreateTaskRequest request) {
        // 获取标签
        List<Tag> tags = null;
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            tags = tagRepository.findByIdInAndUserId(request.getTagIds(), userId);
        }

        // 使用 Factory 创建任务
        Task task = TaskFactory.createTask(
                userId,
                request.getTitle(),
                request.getDescription(),
                request.getDate(),
                request.getTime(),
                request.getCycleType() != null ? request.getCycleType() : Task.CycleType.NONE,
                request.getCycleValue(),
                request.getRemindDays(),
                tags
        );

        // 保存
        Task savedTask = taskRepository.save(task);

        // 发布领域事件
        eventPublisher.publish(new TaskCreatedEvent(savedTask));

        return savedTask;
    }

    /**
     * 获取任务详情
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return 任务
     */
    public Task getTaskById(UUID taskId, UUID userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // 验证用户权限
        if (!task.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to task");
        }

        return task;
    }

    /**
     * 更新任务
     *
     * @param taskId  任务ID
     * @param userId  用户ID
     * @param request 更新请求
     * @return 更新后的任务
     */
    @Transactional
    public Task updateTask(UUID taskId, UUID userId, UpdateTaskRequest request) {
        Task task = getTaskById(taskId, userId);

        // 更新字段
        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getDate() != null) {
            task.setDate(request.getDate());
        }
        if (request.getTime() != null) {
            task.setTime(request.getTime());
        }
        if (request.getCycleType() != null) {
            task.setCycleType(request.getCycleType());
        }
        if (request.getCycleValue() != null) {
            task.setCycleValue(request.getCycleValue());
        }
        if (request.getRemindDays() != null) {
            task.setRemindDays(request.getRemindDays());
        }

        // 更新标签
        if (request.getTagIds() != null) {
            task.clearTags();
            if (!request.getTagIds().isEmpty()) {
                List<Tag> tags = tagRepository.findByIdInAndUserId(request.getTagIds(), userId);
                tags.forEach(task::addTag);
            }
        }

        return taskRepository.update(task);
    }

    /**
     * 完成任务
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return 完成的任务
     */
    @Transactional
    public Task completeTask(UUID taskId, UUID userId) {
        Task task = getTaskById(taskId, userId);
        task.complete();

        Task updatedTask = taskRepository.update(task);

        // 发布领域事件
        eventPublisher.publish(new TaskCompletedEvent(updatedTask));

        return updatedTask;
    }

    /**
     * 取消完成任务
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return 任务
     */
    @Transactional
    public Task uncompleteTask(UUID taskId, UUID userId) {
        Task task = getTaskById(taskId, userId);
        task.uncomplete();
        return taskRepository.update(task);
    }

    /**
     * 软删除任务
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    @Transactional
    public void softDeleteTask(UUID taskId, UUID userId) {
        Task task = getTaskById(taskId, userId);
        task.markDeleted();

        taskRepository.update(task);

        // 发布领域事件
        eventPublisher.publish(new TaskDeletedEvent(task));
    }

    /**
     * 恢复任务
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return 恢复的任务
     */
    @Transactional
    public Task restoreTask(UUID taskId, UUID userId) {
        Task task = getTaskById(taskId, userId);
        task.restore();
        return taskRepository.update(task);
    }

    /**
     * 永久删除任务
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    @Transactional
    public void permanentlyDeleteTask(UUID taskId, UUID userId) {
        Task task = getTaskById(taskId, userId);
        taskRepository.deleteById(taskId);
    }

    /**
     * 搜索任务
     *
     * @param userId  用户ID
     * @param keyword 关键字
     * @param inTrash 是否在回收站
     * @return 匹配的任务列表
     */
    public List<Task> searchTasks(UUID userId, String keyword, Boolean inTrash) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getTasksByUserId(userId);
        }

        List<Task> tasks;
        if (Boolean.TRUE.equals(inTrash)) {
            tasks = taskRepository.findByUserIdAndDeletedAtIsNotNull(userId);
        } else {
            tasks = taskRepository.findByUserIdAndDeletedAtIsNull(userId);
        }

        String lowerKeyword = keyword.toLowerCase();
        return tasks.stream()
                .filter(task -> {
                    boolean titleMatch = task.getTitle() != null &&
                            task.getTitle().toLowerCase().contains(lowerKeyword);
                    boolean descMatch = task.getDescription() != null &&
                            task.getDescription().toLowerCase().contains(lowerKeyword);
                    return titleMatch || descMatch;
                })
                .toList();
    }

    /**
     * 获取未完成任务
     *
     * @param userId 用户ID
     * @return 未完成任务列表
     */
    public List<Task> getUnfinishedTasks(UUID userId) {
        return taskRepository.findByUserIdAndIsCompletedAndDeletedAtIsNull(userId, false);
    }

    /**
     * 获取回收站任务
     *
     * @param userId 用户ID
     * @return 已删除任务列表
     */
    public List<Task> getTrashTasks(UUID userId) {
        return taskRepository.findByUserIdAndDeletedAtIsNotNull(userId);
    }

    /**
     * 为任务分配标签
     *
     * @param taskId 任务ID
     * @param userId 用户ID
     * @param tagIds 标签ID列表
     * @return 更新后的任务
     */
    @Transactional
    public Task assignTagsToTask(UUID taskId, UUID userId, List<UUID> tagIds) {
        Task task = getTaskById(taskId, userId);
        task.clearTags();

        if (tagIds != null && !tagIds.isEmpty()) {
            List<Tag> tags = tagRepository.findByIdInAndUserId(tagIds, userId);
            tags.forEach(task::addTag);
        }

        return taskRepository.update(task);
    }

    /**
     * 获取用户所有任务
     *
     * @param userId 用户ID
     * @return 任务列表
     */
    public List<Task> getTasksByUserId(UUID userId) {
        return taskRepository.findByUserIdAndDeletedAtIsNull(userId);
    }

    /**
     * 按日期范围获取任务
     *
     * @param userId    用户ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 任务列表
     */
    public List<Task> getTasksByDateRange(UUID userId, LocalDate startDate, LocalDate endDate) {
        return taskRepository.findByUserIdAndDateBetweenAndDeletedAtIsNull(userId, startDate, endDate);
    }
}